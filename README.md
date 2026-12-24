# FinUp

Aplicativo Android de finanças pessoais que lê notificações de apps bancários para registrar transações automaticamente, organizar gastos e acompanhar metas.

## 1. O que é

O **FinUp** é um app Android (Kotlin + Jetpack Compose) focado em controle financeiro pessoal. Ele centraliza saldo, movimentações, categorias, metas e notificações financeiras em uma interface com Material 3 e suporte a tema claro/escuro.

## 2. Problema que resolve

Muitas pessoas recebem informações de compras, Pix e pagamentos espalhadas em notificações de diferentes bancos. O FinUp resolve isso ao:

- Capturar notificações de bancos selecionados pelo usuário.
- Interpretar o conteúdo da notificação para identificar valor, tipo (entrada/saída) e contexto da transação.
- Registrar a movimentação automaticamente no histórico local.
- Exibir resumo financeiro, extrato e indicadores para ajudar no acompanhamento do orçamento.

## 3. Tecnologias

- **Linguagem:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Arquitetura:** Clean Architecture (`data`, `domain`, `presentation`) + MVVM
- **Injeção de dependência:** Hilt (Dagger)
- **Persistência local:** Room (transações, notificações, metas, categorias, conta/perfil) e DataStore (sessão/preferências)
- **Assíncrono:** Kotlin Coroutines + Flow
- **Navegação:** Navigation Compose
- **Segurança:** Biometric (AndroidX Biometric) + hash de senha com PBKDF2 (`PBKDF2WithHmacSHA256`)
- **Testes:** JUnit4 (unitários) e Compose UI Test / AndroidX Test (instrumentados)

## 4. Como executar

### Pré-requisitos

- Android Studio recente (compatível com o AGP do projeto)
- Android SDK instalado
- JDK 11+
- Dispositivo/emulador Android com **API 24+** (minSdk 24)

> O projeto está configurado com `compileSdk/targetSdk 37` (conforme `app/build.gradle.kts`). Use um Android Studio/SDK atualizado para evitar problemas de sincronização.

### Passos

1. Clone o repositório:
   ```bash
   git clone https://github.com/Saullo-Programador/FinUp.git
   ```
2. Abra a pasta `FinUp` no Android Studio.
3. Aguarde a sincronização do Gradle.
4. Execute o app no emulador ou em um dispositivo físico (API 24+).

### Execução por linha de comando (opcional)

```bash
# Windows (PowerShell)
.\gradlew.bat assembleDebug

# Linux/macOS
./gradlew assembleDebug
```

### Permissão necessária para captura automática

Para o registro automático funcionar, o usuário precisa conceder acesso de leitura de notificações ao FinUp nas configurações do Android (**Acesso a notificações / Notification Listener**). Em alguns aparelhos (ex.: MIUI/HyperOS), também pode ser necessário permitir inicialização automática (autostart).

## 5. Variáveis de ambiente

Este projeto **não requer variáveis de ambiente** para execução local.

- Não há chaves de API, segredos ou configuração por `.env` no código.
- O arquivo `local.properties` é usado apenas pelo Android Studio/Gradle para apontar o SDK local (ex.: `sdk.dir=...`) e não deve ser versionado.

## 6. Como rodar os testes

### Testes unitários (local)

```bash
# Windows (PowerShell)
.\gradlew.bat test

# Linux/macOS
./gradlew test
```

### Testes instrumentados (dispositivo/emulador)

```bash
# Windows (PowerShell)
.\gradlew.bat connectedAndroidTest

# Linux/macOS
./gradlew connectedAndroidTest
```

> Os testes instrumentados exigem um emulador em execução ou um dispositivo Android conectado com depuração USB ativada.

## 7. Demonstração / telas / preview

| Splash | Login | Cadastro | Dashboard |
| :---: | :---: | :---: | :---: |
| <img width="335" height="747" alt="Tela de splash do FinUp" src="https://github.com/user-attachments/assets/4e311668-495d-47bc-a5a1-ffddba274d31" /> | <img width="335" height="747" alt="Tela de login do FinUp" src="https://github.com/user-attachments/assets/2366400a-eec4-4f81-aa7e-6a0b10480cb6" /> | <img width="335" height="747" alt="Tela de cadastro do FinUp" src="https://github.com/user-attachments/assets/c13ee324-15a9-4d96-8454-7c5f9beb074a" /> | <img width="335" height="747" alt="Dashboard do FinUp" src="https://github.com/user-attachments/assets/21c43569-8f7d-42b3-8241-e255ab390768" /> |

### Principais telas/fluxos

- Autenticação (cadastro, login, recuperação de senha e biometria)
- Dashboard com resumo financeiro
- Extrato de transações
- Criação/edição de transações manuais
- Metas financeiras
- Notificações capturadas
- Seleção de bancos monitorados
- Configurações, perfil e tema claro/escuro

## 8. Limitações conhecidas

- **Parsing por heurística:** a identificação de transações depende do texto da notificação (regex/padrões). Mensagens com formato incomum ou ambíguo podem não ser reconhecidas.
- **Sem integração bancária oficial:** o app não usa Open Finance/API dos bancos; a automação depende das notificações recebidas no dispositivo.
- **Dados locais apenas:** as informações são armazenadas localmente (Room/DataStore), sem sincronização em nuvem ou conta online.
- **Conta local única:** o fluxo de autenticação foi pensado para uma conta local por instalação.
- **Dependência de permissão do sistema:** a captura automática só funciona com acesso a notificações concedido; fabricantes podem aplicar restrições adicionais (ex.: autostart/bateria).
- **Cobertura de bancos/formatos:** há um catálogo de bancos suportados e fallback por palavras-chave, mas nem todos os apps/formatos de notificação são garantidos.
- **Ambiente de build:** por usar versões recentes de SDK/AGP, pode ser necessário atualizar Android Studio e SDK para compilar o projeto.
