# Pop Organize teste build 68

Prévia Android `1.0.17-teste`, código 68, pacote `br.com.poporganize.app.teste`.

A assistente de IA foi ocultada para todos os perfis, inclusive administradores. O Android não apresenta o atalho Pop nem abre a tela da assistente. O site também oculta os botões Criar com a Pop e o botão flutuante, mantendo o cadastro manual de tarefas.

As tarefas, a repetição e a sincronização existentes foram preservadas. O código da assistente e os contratos do servidor foram mantidos para permitir uma reativação futura; esta alteração retira o acesso pelas interfaces atualizadas.

APK performance otimizado, com a mesma assinatura das prévias anteriores. Instale como atualização, sem desinstalar nem apagar os dados:

```text
adb -s SERIAL_OU_IP:PORTA install -r Pop-Organize-1.0.17-teste-build68.apk
```

O resumo SHA-256 fica em `SHA256.txt`. Esta entrega não publica uma versão na Google Play.

Verificações web: compilação, TypeScript, 14 testes de acesso e permissões, seis cenários HTTP e conferência das telas em desktop e celular com perfis de colaborador e administrador. A criação manual permaneceu visível nos dois casos. A versão web foi publicada em 16/11/2026, com backup `/var/www/pop-organize-hide-ai-backup-20261116T170409Z`.

Compilação Android performance concluída. Assinatura v2 e alinhamento de 16 KB validados. O aparelho estava desconectado do ADB no momento da entrega; a instalação deste APK fica pendente de reconexão.
