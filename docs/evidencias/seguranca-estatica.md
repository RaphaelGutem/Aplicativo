# Revisão de segurança proporcional ao MVP

Revisão de30/11/2026, atualizada para o cliente conversacional preparado. Inspeção estática e de contrato; não é pentest, certificação ou garantia de segurança.

## Escopo, método e ferramentas

AndroidManifest, backup, armazenamento Room, DAO, logs/segredos, login, cliente HTTPS e dependências. Inspeção dirigida com rg, árvore Gradle e Android Lint; nenhuma alegação de varredura deriva apenas de busca textual. Lint atual: zero erros,18 avisos.

Foi tentado OWASP Dependency-Check13.0.0, inicialmente com `--updateonly`. A atualização da base NVD terminou com código8 e mensagem de chave API inválida/ausente. Não havia credencial NVD/Snyk disponível. **O scanner de dependências não chegou a executar análise nem produzir inventário de CVEs**. Log: [owasp-atualizacao-falhou.txt](seguranca/owasp-atualizacao-falhou.txt). Não se interpreta falha de ferramenta como zero vulnerabilidades.

A alternativa não funcional permitida pelo enunciado foi executada com JMeter/SQLite; isso mede carga e não substitui avaliação de segurança.

## Achados e controles comprovados

| Classe | Evidência | Situação |
|---|---|---|
| Limitação confirmada | Login valida campos localmente; não autentica identidade nem separa registros por conta | Limite explícito do MVP |
| Risco potencial | Perfil, e-mail e relatos no Room sem criptografia de aplicação | Armazenamento interno/backup desativado não mitigam dispositivo comprometido |
| Controle existente preservado | allowBackup=false; MainActivity lançadora exportada | Não se expandiu exposição de componentes |
| Mudança necessária | INTERNET declarada para cliente preparado; usesCleartextTraffic=false | Não corresponde ao Manifest antigo sem rede |
| Controle implementado | Endpoint somente HTTPS, sem userinfo/query/fragment; sem redirects; certificados padrão; timeouts10s/15s; resposta limitada a64KiB | Sem endpoint configurado por padrão; TLS real não testado |
| Controle implementado | Consentimento explícito e somente histórico de mensagens; sem anexar perfil ou consultar Room | Backend futuro exige política de tratamento/retenção |
| Controle implementado | Chave de provedor não é aceita como parâmetro de configuração; URL pública por Gradle | Nenhum segredo foi adicionado aos arquivos alterados |
| Controle existente | SQL parametrizado e update/transação condicionais de status | Testes Room/DAO verificam estados e retenção |

Testes de contrato instrumentados validaram rejeição de URL insegura, serialização, respostas parciais e rejeição de JSON/categoria inválidos. O transporte é injetado; isso **não** prova conectividade, certificados, autenticação do futuro proxy ou qualidade de um modelo.

## Riscos e recomendações

1. Antes de habilitar URL pública, fornecer backend/provedor, autenticação/autorização reais, limitação de uso, segredo no servidor e política de privacidade. O login demonstrativo não pode autenticar o proxy.
2. Limites de tamanho e validação de enum reduzem entradas inválidas, mas não eliminam alucinações, prompt injection ou vazamento pelo provedor. Revisão humana antes de persistir é obrigatória no fluxo.
3. Executar scanner com base de vulnerabilidades disponível e avaliar as dependências identificadas. Essa meta de RNF permanece não comprovada.
4. Reavaliar criptografia, retenção e exclusão de perfil antes de usar dados pessoais reais. O MVP possui apenas um perfil por instalação.
5. Efetuar testes contra endpoint real, incluindo falhas de rede/TLS e política de resposta. Não há implementação de backend nesta entrega.

## Assinatura do APK: evidência histórica

O registro anterior desta revisão executou apksigner e verificou um APK com SHA256 `2F5EA28E18AFEE9CCC1B814FFEEFED521A5B995A6878D15A87AACA65DEB238C0`, esquema v2 e um assinante. Esse hash **não identifica o novo APK desta branch**. Assinatura não comprova ausência de vulnerabilidades ou comportamento malicioso. O build atual foi aprovado, sem publicação/assinatura de release.
