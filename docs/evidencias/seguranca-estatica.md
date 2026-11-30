# Revisão de segurança proporcional ao MVP

Data da revisão: 30/11/2026. Esta análise é estática e limitada ao código e build local; não equivale a pentest, certificação ou garantia de segurança.

## Escopo e metodologia

- Inspeção de `AndroidManifest.xml`, regras de backup e extração de dados, Room/DAO, login demonstrativo, logs e referências de rede/segredos.
- `rg` para `Log`, `println`, chaves, tokens, senhas, HTTP e configuração de rede no código versionado.
- `./gradlew.bat :app:dependencies --configuration debugRuntimeClasspath` para resolver a árvore usada pelo build.
- `./gradlew.bat lintDebug` para verificação estática Android. Resultado: sucesso; relatório em `app/build/reports/lint-results-debug.html` (artefato local não versionado).

## Achados confirmados e correção

| Classificação | Achado/evidência | Ação |
|---|---|---|
| Corrigido | `android:allowBackup="true"` permitia que o banco local e a localização opcional entrassem no fluxo padrão de backup/transferência do Android. As regras XML estavam vazias. | Alterado para `android:allowBackup="false"` no Manifest. |
| Confirmado | O Manifest não declara permissões, `INTERNET`, cleartext, `networkSecurityConfig` ou componentes exportados além da `MainActivity` lançadora. | Nenhuma mudança necessária. |
| Confirmado | Não foram encontrados logs explícitos nem segredos textuais nos arquivos analisados. | Nenhuma mudança necessária. |
| Confirmado | O DAO usa parâmetros vinculados (`:id`), não concatenação de SQL. | Nenhuma mudança necessária. |

## Riscos potenciais e limites

- O Room local não usa criptografia de banco. Para o MVP, os dados ficam no armazenamento interno do app e o backup foi desativado; ainda assim, um dispositivo comprometido/roteado não é uma ameaça mitigada.
- O login é somente validação local demonstrativa: não autentica usuários, não mantém sessão e não deve ser tratado como controle de acesso.
- A árvore de dependências foi resolvida com sucesso, mas não há Snyk, OWASP Dependency-Check ou scanner de CVEs configurado/executado. Não é possível concluir ausência de vulnerabilidades em dependências.
- Não há cliente de rede nem backend no escopo atual; por isso TLS, autenticação de API e pinagem de certificado não foram aplicáveis nesta revisão.

## Recomendações priorizadas

1. Antes de autenticação ou dados pessoais reais, definir autenticação, autorização e política de sessão; não reutilizar o login demonstrativo.
2. Reavaliar criptografia em repouso e política de retenção quando o app armazenar dados sensíveis.
3. Incluir scanner de dependências no CI quando houver ferramenta/credencial aprovada e registrar a saída.
4. Manter `allowBackup="false"` enquanto a política de cópia e recuperação de dados não for definida.

## Assinatura do APK existente

Na consolidação documental de 30/11/2026, foi executado `apksigner verify --verbose app/build/outputs/apk/debug/app-debug.apk`, sem recompilar o app. Resultado: `Verifies`, esquema v2 verificado e um assinante; v1, v3, v3.1, v3.2, v4 e SourceStamp não verificados nesse artefato.

SHA-256 do arquivo analisado: `2F5EA28E18AFEE9CCC1B814FFEEFED521A5B995A6878D15A87AACA65DEB238C0`.

Essa evidência substitui a afirmação antiga do commit `6e7a8f5` para o artefato local disponível. Não é scanner de vulnerabilidades, não verifica ausência de código malicioso e não comprova que outro APK tenha a mesma assinatura/hash.
