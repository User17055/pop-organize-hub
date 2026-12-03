package br.com.poporganize.shared

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

/*
 * Lembrete e duracao de tarefa: as contas, sem tela.
 *
 * Os dois campos atravessam o fio como TEXTO, e os tres lados precisam ler o mesmo texto do mesmo
 * jeito. As regras aqui copiam as que ja existem do outro lado:
 *
 * - lembrete: `reminderOffsetMinutes` do Android (`PopNotifications.kt`). O servidor guarda o texto
 *   como veio, um por pessoa (`nativeRemindersByUser`), sem interpretar.
 * - duracao: `parseTaskDuration`/`formatTaskDuration` do servidor (`src/lib/task-duration.ts`), que
 *   sao as mesmas do Android (`CalendarAgenda.kt`). Texto fora desse formato o servidor grava como
 *   "sem duracao", entao escrever qualquer outra coisa aqui apagaria a duracao calado.
 *
 * Fica no commonMain, e nao no iosMain, para que a previa desktop exercite as contas que decidem
 * quando o iPhone toca.
 */

internal const val SEM_LEMBRETE = "Sem lembrete"
internal const val LEMBRETE_NO_HORARIO = "No horário"
internal const val SEM_DURACAO = "Sem duração"

/** As mesmas opcoes prontas do Android, na mesma ordem. "Sem lembrete" e o padrao do servidor. */
internal val opcoesDeLembrete = listOf(
    SEM_LEMBRETE,
    LEMBRETE_NO_HORARIO,
    "15 minutos antes",
    "30 minutos antes",
    "1 hora antes",
    "1 dia antes",
)

/** Teto do lembrete personalizado: um ano. Acima disso a conta de minutos deixa de fazer sentido. */
private const val ANTECEDENCIA_MAXIMA = 365L * 24L * 60L

/**
 * Minutos de antecedencia, ou `null` quando o lembrete esta desligado ou nao se entende.
 *
 * "Sem lembrete" (servidor e iPhone) e "Sem notificacao" (Android) sao o mesmo desligado. `null`
 * quer dizer "nao toca": e a regra do Android, adotada aqui em 27/11.
 */
internal fun antecedenciaDoLembrete(lembrete: String): Int? {
    val texto = lembrete.trim().lowercase()
    if (texto == "no horário") return 0
    val partes = Regex("""^(\d+)\s*(min|minuto|minutos|hora|horas|dia|dias)(?:\s+antes)?$""")
        .matchEntire(texto) ?: return null
    val quantidade = partes.groupValues[1].toLongOrNull()?.takeIf { it > 0 } ?: return null
    val minutos = when (partes.groupValues[2]) {
        "min", "minuto", "minutos" -> quantidade
        "hora", "horas" -> quantidade * 60L
        else -> quantidade * 24L * 60L
    }
    return minutos.takeIf { it <= ANTECEDENCIA_MAXIMA }?.toInt()
}

internal fun lembreteLigado(lembrete: String): Boolean = antecedenciaDoLembrete(lembrete) != null

/** "Sem notificacao" do Android vira o "Sem lembrete" daqui, para o seletor marcar a opcao certa. */
internal fun lembreteNormalizado(lembrete: String): String =
    if (lembreteLigado(lembrete)) lembrete.trim() else SEM_LEMBRETE

/** Mesmo texto que o Android grava no personalizado ("2 horas antes"), que a regex acima le. */
internal fun lembretePersonalizado(quantidade: Int, unidade: String): String {
    val n = quantidade.coerceAtLeast(1)
    val nome = when (unidade) {
        "hora" -> if (n == 1) "hora" else "horas"
        "dia" -> if (n == 1) "dia" else "dias"
        else -> if (n == 1) "minuto" else "minutos"
    }
    return "$n $nome antes"
}

/** Titulo do aviso. Com antecedencia diz quanto falta; sem ela, que chegou a hora. */
internal fun tituloDoAviso(primeiroNome: String, antecedencia: Int): String {
    val nome = primeiroNome.trim()
    val quando = when {
        antecedencia <= 0 -> "chegou a hora"
        antecedencia % (24 * 60) == 0 -> (antecedencia / (24 * 60)).let { "daqui a $it ${if (it == 1) "dia" else "dias"}" }
        antecedencia % 60 == 0 -> (antecedencia / 60).let { "daqui a $it ${if (it == 1) "hora" else "horas"}" }
        else -> "daqui a $antecedencia minutos"
    }
    return if (nome.isBlank()) "Pop Organize: $quando" else "$nome, $quando"
}

/**
 * Quando o aviso de uma tarefa toca: cada horario dela menos a antecedencia do lembrete.
 *
 * Lista vazia quando o lembrete esta desligado (a regra do Android) ou quando a tarefa nao tem data
 * e hora. `recurrenceTimes` vence o `dueTime`, como na agenda: tarefa do painel so tem o primeiro.
 *
 * A conta e feita no relogio local, em minutos corridos, sem fuso: "1 dia antes" das 08:00 de
 * terca e 08:00 de segunda, que e o que a pessoa espera ler.
 */
internal fun momentosDoAviso(task: PopTask): List<LocalDateTime> {
    val antecedencia = antecedenciaDoLembrete(task.reminder) ?: return emptyList()
    val data = parseIsoDate(task.dueDate) ?: return emptyList()
    val horarios = task.recurrenceTimes.filter { it.isNotBlank() }.ifEmpty { listOf(task.dueTime) }
    return horarios.mapNotNull { horario ->
        val (hora, minuto) = horaParaHoraMinuto(horario) ?: return@mapNotNull null
        val corrido = data.toEpochDays().toLong() * 1440L + hora * 60L + minuto - antecedencia
        val dia = LocalDate.fromEpochDays(corrido.floorDiv(1440L).toInt())
        val minutoDoDia = corrido.mod(1440L).toInt()
        LocalDateTime(dia.year, dia.monthNumber, dia.dayOfMonth, minutoDoDia / 60, minutoDoDia % 60)
    }.distinct()
}

/** Minutos da duracao, ou `null`. Mesma regex e mesmos limites (1 a 1440) do servidor. */
internal fun duracaoEmMinutos(duracao: String): Int? {
    val texto = duracao.trim().lowercase()
    if (texto.isBlank() || texto == "sem duração") return null
    if (!Regex("""^(?:\d+\s*(?:horas?|h)(?:\s*\d+\s*(?:minutos?|min|m))?|\d+\s*(?:minutos?|min|m)?)$""").matches(texto)) return null
    val horas = Regex("""(\d+)\s*(?:horas?|h)""").find(texto)
    val minutos = Regex("""(\d+)\s*(?:minutos?|min|m)(?![a-z])""").find(texto)
    val h = horas?.groupValues?.get(1)?.toLongOrNull() ?: if (horas == null) 0L else return null
    val m = minutos?.groupValues?.get(1)?.toLongOrNull() ?: if (minutos != null) return null else if (horas == null) texto.toLongOrNull() ?: return null else 0L
    if (h !in 0L..24L || m !in 0L..1440L) return null
    return (h * 60L + m).takeIf { it in 1L..1440L }?.toInt()
}

/** O texto que o servidor grava (`formatTaskDuration`): "45 min", "2 h", "1 h 30 min". */
internal fun rotuloDaDuracao(minutos: Int?): String = when {
    minutos == null || minutos < 1 || minutos > 1440 -> SEM_DURACAO
    minutos < 60 -> "$minutos min"
    minutos % 60 == 0 -> "${minutos / 60} h"
    else -> "${minutos / 60} h ${minutos % 60} min"
}

/**
 * Duracao a partir do inicio e do termino. Termino antes do inicio e do dia seguinte (23:00 ate
 * 01:00 = 2 h), como no Android. Termino igual ao inicio nao e duracao nenhuma: `null`.
 */
internal fun duracaoPeloTermino(inicio: String, termino: String): Int? {
    val (hi, mi) = horaParaHoraMinuto(inicio) ?: return null
    val (ht, mt) = horaParaHoraMinuto(termino) ?: return null
    val diferenca = (ht * 60 + mt) - (hi * 60 + mi)
    val minutos = if (diferenca < 0) diferenca + 1440 else diferenca
    return minutos.takeIf { it in 1..1440 }
}

/** Hora em que a tarefa termina, com o aviso de dia seguinte quando passa da meia-noite. */
internal fun terminoDaTarefa(inicio: String, duracao: String): String? {
    val (h, m) = horaParaHoraMinuto(inicio) ?: return null
    val minutos = duracaoEmMinutos(duracao) ?: return null
    val fim = h * 60 + m + minutos
    val texto = horaFormatada((fim % 1440) / 60, fim % 60)
    return if (fim >= 1440) "$texto do dia seguinte" else texto
}
