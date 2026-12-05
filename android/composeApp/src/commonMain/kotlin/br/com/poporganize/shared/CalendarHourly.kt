package br.com.poporganize.shared

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDate
import kotlin.math.ceil

internal data class HourlyAppointment(val task: PopTask, val time: String?, val projected: Boolean)

private data class HourlyPlacement(
    val appointment: HourlyAppointment,
    val start: Int,
    val end: Int,
    val column: Int,
    val columns: Int,
)

/** Eventos que se sobrepõem dividem a largura, mantendo o horário na posição real do dia. */
private fun placeHourlyAppointments(appointments: List<HourlyAppointment>, hourHeight: Float): List<HourlyPlacement> {
    data class Interval(val appointment: HourlyAppointment, val start: Int, val end: Int)
    val intervals = appointments.mapNotNull { appointment ->
        val parts = appointment.time?.split(':') ?: return@mapNotNull null
        val hour = parts.getOrNull(0)?.toIntOrNull() ?: return@mapNotNull null
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: return@mapNotNull null
        if (hour !in 0..23 || minute !in 0..59) return@mapNotNull null
        val start = hour * 60 + minute
        val minimum = ceil(42f * 60f / hourHeight).toInt().coerceAtLeast(30)
        val duration = (duracaoEmMinutos(appointment.task.duration) ?: 30).coerceAtLeast(minimum)
        Interval(appointment, start, (start + duration).coerceAtMost(1440))
    }.sortedWith(compareBy<Interval> { it.start }.thenByDescending { it.end })
    val groups = mutableListOf<List<Interval>>()
    var current = mutableListOf<Interval>()
    var furthestEnd = 0
    intervals.forEach { interval ->
        if (current.isNotEmpty() && interval.start >= furthestEnd) {
            groups += current
            current = mutableListOf()
        }
        current += interval
        furthestEnd = maxOf(furthestEnd, interval.end)
    }
    if (current.isNotEmpty()) groups += current
    return groups.flatMap { group ->
        val occupiedUntil = mutableListOf<Int>()
        val positions = group.map { interval ->
            val free = occupiedUntil.indexOfFirst { it <= interval.start }
            val column = if (free >= 0) free else occupiedUntil.size.also { occupiedUntil += 0 }
            occupiedUntil[column] = interval.end
            interval to column
        }
        positions.map { (interval, column) ->
            HourlyPlacement(interval.appointment, interval.start, interval.end, column, occupiedUntil.size)
        }
    }
}

@Composable
internal fun CalendarHourlyAgenda(
    date: LocalDate,
    appointments: List<HourlyAppointment>,
    zoom: Float,
    onZoom: (Float) -> Unit,
    onOpen: (PopTask) -> Unit,
) {
    val hourHeight = zoom.coerceIn(58f, 180f)
    val placements = remember(appointments, hourHeight) { placeHourlyAppointments(appointments, hourHeight) }
    val untimed = remember(appointments) { appointments.filter { it.time == null } }
    val now by produceState(initialValue = horaAgora(), key1 = date) {
        if (date == todayDate()) {
            while (true) {
                value = horaAgora()
                delay(30_000)
            }
        }
    }
    val currentZoom by rememberUpdatedState(zoom)
    val zoomCallback by rememberUpdatedState(onZoom)
    Column(Modifier.fillMaxWidth().pointerInput(Unit) {
        detectTransformGestures { _, _, scale, _ ->
            if (scale != 1f) zoomCallback((currentZoom * scale).coerceIn(58f, 180f))
        }
    }) {
        BoxWithConstraints(Modifier.fillMaxWidth().height((hourHeight * 24 + 40).dp)) {
            val gutter = 52.dp
            val available = maxWidth - gutter
            repeat(24) { hour ->
                Row(Modifier.fillMaxWidth().offset(y = (hour * hourHeight).dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text("${hour.toString().padStart(2, '0')}:00", fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(gutter))
                    HorizontalDivider(modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .5f))
                }
            }
            placements.forEach { placement ->
                val task = placement.appointment.task
                val width = available / placement.columns
                val height = ((placement.end - placement.start) * hourHeight / 60f).coerceAtLeast(42f)
                val tint = when (task.priority) {
                    Priority.Urgent -> MaterialTheme.colorScheme.error
                    Priority.High -> PopOrange
                    Priority.Medium -> PopBlue
                    Priority.Low -> PopGreen
                }
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, tint.copy(alpha = .8f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.offset(
                        x = gutter + width * placement.column,
                        y = (placement.start * hourHeight / 60f).dp + 5.dp,
                    ).width((width - 6.dp).coerceAtLeast(1.dp)).height(height.dp)
                        .clickable(enabled = !placement.appointment.projected) { onOpen(task) },
                ) {
                    Column(Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                        Text(task.title, fontWeight = FontWeight.SemiBold, fontSize = 12.sp,
                            maxLines = if (height >= 75f) 2 else 1, overflow = TextOverflow.Ellipsis)
                        Text(placement.appointment.time.orEmpty(), fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (height >= 100f && task.assignee.isNotBlank()) {
                            Text(task.assignee, fontSize = 10.sp, maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            if (date == todayDate()) {
                val parts = now.split(':')
                val minute = (parts.getOrNull(0)?.toIntOrNull() ?: 0) * 60 +
                    (parts.getOrNull(1)?.toIntOrNull() ?: 0)
                Row(Modifier.fillMaxWidth().offset(y = (minute * hourHeight / 60f).dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text(now, color = MaterialTheme.colorScheme.error, fontSize = 11.sp,
                        fontWeight = FontWeight.Bold, modifier = Modifier.width(gutter))
                    Box(Modifier.size(6.dp).background(MaterialTheme.colorScheme.error, CircleShape))
                    HorizontalDivider(modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.error, thickness = 1.5.dp)
                }
            }
        }
        if (untimed.isNotEmpty()) {
            Text("Sem horário", fontSize = 11.sp, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 12.dp, bottom = 6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                untimed.forEach { appointment ->
                    Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().clickable(enabled = !appointment.projected) {
                            onOpen(appointment.task)
                        }) {
                        Text(appointment.task.title, modifier = Modifier.padding(12.dp),
                            fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
