# Arquitetura Definitiva de Segurança Criptográfica (PBKDF2, Salt e Android Keystore) & Gestão de Intenção de Registo/Login

Plano de implementação final incorporando as especificações criptográficas de nível bancário e tratamento rigoroso de intenções:
1. **Derivação Criptográfica Robusta para PIN de 6 Dígitos**: Uso de **PBKDF2-HMAC-SHA256** com alto número de iterações, salt aleatório e individual por UID, comparação em tempo constante (`MessageDigest.isEqual`), e proteção contra força bruta com atrasos progressivos (lockout após tentativas falhadas).
2. **Distinção de Intenção (Registo vs Login)**:
   - No fluxo **"Quero criar conta"**: se o utilizador autenticar com um Google ID que **já possui** um perfil em `users/{uid}` no Firestore, a aplicação deteta a duplicidade, informa o utilizador e encaminha para o fluxo de login ("Já tenho conta"), sem sobrescrever dados.
   - No fluxo **"Já tenho conta"**: se o UID **não tiver** perfil no Firestore, a aplicação rejeita e avisa que não existe conta Clarifica associada.
3. **Biometria Segura por UID**: Biometria associada ao UID e validada de forma independente, com fallback garantido para o PIN caso a biometria do dispositivo seja alterada.

## User Review Required

> [!IMPORTANT]
> - **Criptografia do PIN (PinManager):**
>   - **PBKDF2-HMAC-SHA256** (ex: 15,000 iterações, chave de 256 bits).
>   - `salt` de 16 bytes gerado aleatoriamente com `SecureRandom` para cada UID.
>   - Comparação segura em tempo constante (`MessageDigest.isEqual`).
>   - Proteção anti-brute-force: contador de tentativas falhadas armazenado de forma segura no dispositivo, aplicando backoff exponencial (bloqueio temporário após 5 falhas).
> - **Controlo de Intenção:**
>   - "Já tenho conta" exige que o perfil exista no Firestore.
>   - "Quero criar conta" valida se o perfil já existe; se existir, impede a criação de duplicados e transiciona para o login.

## Open Questions

- Nenhuma. O plano está tecnicamente rigoroso e pronto.

---

## Fluxo Definitivo

### 1. Já tenho conta
```mermaid
flowchart TD
    A[Início: Já tenho conta] --> B[Google Sign-In]
    B --> C[Obter Firebase UID]
    C --> D{Existe documento users/uid no Firestore?}
    D -- Não --> E[Erro: Conta Clarifica não encontrada. Sugerir criar conta]
    D -- Sim --> F{Existe PIN local configurado para o UID?}
    F -- Não --> G[Configurar PIN novo]
    F -- Sim --> H[Apresentar UnlockScreen para introduzir PIN ou Biometria]
    G --> I[Entrada na Home]
    H --> I
```

### 2. Quero criar conta
```mermaid
flowchart TD
    A[Início: Quero criar conta] --> B[Intro -> Sexo e Idade]
    B --> C[Google Sign-In Obrigatório]
    C --> D[Obter Firebase UID]
    D --> E{Já existe documento users/uid no Firestore?}
    E -- Sim --> F[Aviso: Conta já registada. Redirecionar para login]
    E -- Não --> G[Criar perfil no Firestore users/uid]
    G --> H[Configurar PIN seguro PBKDF2 + Salt]
    H --> I[Ativar biometria opcional]
    I --> J[Entrada na Home]
```

---

## Proposed Changes

### 1. Security: PBKDF2 PinManager & Biometrics por UID

#### [MODIFY] [PinManager.kt](file:///C:/Users/laptop-costa/Documents/clarifica/app/app/src/main/java/com/example/clarifica/core/ui/data/security/PinManager.kt)
- Implementação de `PinManager` com:
  - `savePin(uid: String, pin: String)`: Gera `salt` com `SecureRandom`, deriva hash via `SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")`, e guarda `hash`, `salt` e estado de tentativas num armazenamento cifrado com chaves no Android Keystore.
  - `verifyPin(uid: String, pin: String): Boolean`: Deriva o hash do PIN inserido com o `salt` guardado daquele UID e compara usando `MessageDigest.isEqual`. Controla tentativas falhadas e atrasos progressivos.
  - `hasPin(uid: String): Boolean`
  - `clearPin(uid: String)`
  - Gestão de biometria por UID (`setBiometricEnabled(uid, boolean)`, `isBiometricEnabled(uid)`).

---

### 2. Onboarding & Intention Handling

#### [MODIFY] [OnboardingScreen.kt](file:///C:/Users/laptop-costa/Documents/clarifica/app/app/src/main/java/com/example/clarifica/features/onboarding/ui/OnboardingScreen.kt)
- Ecrã inicial com seleção de intenção: **"Já tenho conta"** vs **"Quero criar conta"**.
- Tratamento explícito no ViewModel para validação de existência de perfil no Firestore em ambos os fluxos, evitando duplicados ou logins fantasma.

---

## Verification Plan

### Automated Tests
- Executar `./gradlew assembleDebug` para confirmar a compilação do `PinManager` criptográfico e do novo fluxo de intenção.

### Manual Verification
- Testar "Já tenho conta" com UID sem perfil (bloqueia com aviso).
- Testar "Quero criar conta" com UID que já tem perfil (bloqueia duplicação e redireciona).
- Testar introdução incorreta repetida de PIN para validar o bloqueio progressivo (backoff).
- Testar desbloqueio bem-sucedido por PIN ou Biometria.
