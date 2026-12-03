# 🏋️ UniforGym

Aplicativo Android para a academia da Unifor, que conecta **alunos** e **professores** em um só lugar: treinos, aulas, publicações, notificações e conversas.

> Projeto acadêmico — Universidade de Fortaleza (Unifor).

---

## 📌 Descrição do projeto

O **UniforGym** é um aplicativo mobile nativo que facilita a rotina de quem treina na academia universitária. Ele possui dois perfis de uso:

**Aluno**
- Cadastro, login e recuperação/alteração de senha
- Feed de publicações com comentários
- Consulta e acompanhamento de treinos (*Meus Treinos*) e detalhes de cada exercício
- Visualização de exercícios disponíveis
- Visualização de aulas e inscrição nelas
- Conversas com professores e chatbot de apoio
- Recebimento de notificações
- Perfil e configurações editáveis

**Professor**
- Tela inicial própria com criação de publicações
- Gerenciamento de treinos e exercícios (adicionar, editar)
- Gerenciamento de aulas (adicionar, editar, visualizar detalhes)
- Envio de notificações aos alunos
- Conversas com alunos

---

## 👥 Integrantes da equipe

- Lucas Soares
- Enzo Francisco
- Carlos Eduardo
- Daniel Augusto
- José Alves

---

## 🛠️ Tecnologias utilizadas

- **Linguagem:** Kotlin
- **IDE:** Android Studio
- **Build:** Gradle (Kotlin DSL) com Version Catalog (`gradle/libs.versions.toml`)
- **Interface:** XML Layouts, Material Components, ConstraintLayout, CardView, Fragments
- **Backend (BaaS):** Firebase
  - Firebase Authentication (login e cadastro)
  - Cloud Firestore (banco de dados NoSQL)
  - Firebase Analytics
- **SDK Android:** minSdk 24 · targetSdk 37
- **Testes:** JUnit, Espresso

---

## ▶️ Instruções básicas de execução

### Pré-requisitos
- [Android Studio](https://developer.android.com/studio) atualizado
- JDK 11 ou superior (o Android Studio já inclui um)
- Android SDK instalado (API 37)
- Um emulador ou celular Android (Android 7.0 / API 24 ou superior)
- Conexão com a internet (o app usa Firebase)

### Passo a passo

1. **Clone o repositório**
   ```bash
   git clone https://github.com/SEU_USUARIO/UniforGym_Telas.git
   ```
2. **Abra no Android Studio:** `File > Open` e selecione a pasta `UniforGym_Telas`.
3. **Aguarde o Gradle Sync** terminar (o Android Studio baixa as dependências sozinho e cria o `local.properties` com o caminho do seu SDK).
4. **Confirme que o arquivo `app/google-services.json` existe** (já incluído no repositório, necessário para conectar ao Firebase).
5. **Selecione um dispositivo** (emulador ou celular com depuração USB) e clique em **Run ▶**.

### Executar testes
```bash
./gradlew test                 # testes unitários
./gradlew connectedAndroidTest # testes instrumentados (precisa de dispositivo)
```

---

## 📁 Estrutura de pastas

```
UniforGym_Telas/
├── app/
│   ├── google-services.json            # Configuração do Firebase
│   ├── build.gradle.kts                # Dependências e configuração do módulo
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml     # Declaração das Activities
│       │   ├── java/com/example/uniforgym_telas/
│       │   │   ├── (Activities e Fragments do app)
│       │   │   │   ├── Autenticação:   Splash, Login, Cadastro, RecuperarSenha, AlterarSenha
│       │   │   │   ├── Aluno:          TelaInicial, MeusTreinos, TreinoDetalhe, ExerciciosDisponiveis, Aulas, AulasDetalhes
│       │   │   │   ├── Professor:      TelaInicialProf, MeusTreinosProf, AdicionarExercicioProf,
│       │   │   │   │                   EditarExercicioProf, AulasProf, AdicionarAula, EditarAula
│       │   │   │   ├── Social:         CriarPublicacao, Comentario, Conversas, ChatIndividual, ChatBot
│       │   │   │   ├── Notificações:   Notificacoes, EnviarNotificacao
│       │   │   │   └── Utilitários:    BottomNavHelper, BarraNavegacao, NotificacaoUi
│       │   └── res/
│       │       ├── layout/             # Telas (XML)
│       │       ├── drawable/           # Ícones e imagens
│       │       ├── mipmap-*/           # Ícone do app
│       │       └── values/             # Cores, strings e temas
│       ├── test/                       # Testes unitários
│       └── androidTest/                # Testes instrumentados
├── gradle/
│   ├── libs.versions.toml              # Catálogo de versões das dependências
│   └── wrapper/                        # Gradle Wrapper
├── build.gradle.kts                    # Configuração raiz do Gradle
├── settings.gradle.kts
├── gradle.properties
├── gradlew / gradlew.bat
└── README.md
```

---

## 🗄️ Banco de dados (Cloud Firestore)

Coleções utilizadas pelo app:

| Coleção | Finalidade |
|---------|-----------|
| `usuarios` | Dados dos usuários (aluno/professor) |
| `perfil` | Informações de perfil |
| `treinos` | Treinos cadastrados |
| `exercicios` | Exercícios disponíveis |
| `ficha_treino` | Ficha de treino do aluno |
| `ultimo_treino_aluno` | Último treino realizado pelo aluno |
| `aulas` | Aulas oferecidas |
| `inscricoes` | Inscrições dos alunos nas aulas |
| `notificacoes` | Notificações enviadas |

---

## 📄 Licença

Projeto desenvolvido para fins acadêmicos.
