# Credenciais de Avaliação — M4

| Campo  | Valor                               |
| ------ | ----------------------------------- |
| Grupo  | G08 — Gestão de Clínica Veterinária |
| Versão | v02                                 |
| Data   | 04/12/2026                          |
| Issue  | I146                                |

> **Ficheiro só para o ZIP da submissão.** Não é versionado no repositório. As contas são temporárias e limitadas, com dados fictícios, e são bloqueadas ou removidas depois da avaliação.

## 1. Endereços

| Componente            | Endereço                                                                                                                                                                 |
| --------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| Backend (Swagger)     | https://clinica-g08-api-ehf2bfe5fweuaner.spaincentral-01.azurewebsites.net/swagger                                                                                       |
| Frontend web          | https://white-tree-0e6639710.8.azurestaticapps.net                                                                                                                       |
| Aplicação móvel (APK) | `04-artefactos-tecnicos/04.19-releases-e-deployment/m4-apk-avaliacao-v01/clinica-g08-b2a01e7.apk` (Android 8.0 ou superior; SHA-256 em `SHA256-apk.txt`, na mesma pasta) |

## 2. Contas

| Perfil                                       | Conta                                | Palavra-passe        | Onde usar   |
| -------------------------------------------- | ------------------------------------ | -------------------- | ----------- |
| Administrador                                | `admin@clinica-g08.test`             | `Demo-z8AJrx6ETK#26` | Web, API    |
| Rececionista                                 | `rececao@clinica-g08.test`           | `Demo-YnYJvXuj6q#26` | Web, API    |
| Rececionista (bloqueada — deve ser recusada) | `rececao.bloqueada@clinica-g08.test` | `Demo-hF2a6QZkJ0#26` | Web, API    |
| Veterinário                                  | `vet.ana@clinica-g08.test`           | `Demo-PQ2sbPUIoo#26` | Web, API    |
| Veterinário                                  | `vet.bruno@clinica-g08.test`         | `Demo-9MCt6U5zNE#26` | Web, API    |
| Auxiliar de Veterinário (com autorização)    | `aux.carla@clinica-g08.test`         | `Demo-jRBIiqdZJA#26` | Web, API    |
| Auxiliar de Veterinário (sem autorização)    | `aux.diogo@clinica-g08.test`         | `Demo-uieFJHWIen#26` | Web, API    |
| Cliente (Bobi e Mia)                         | `cliente.joao@clinica-g08.test`      | `Demo-4dP06SlCni#26` | Mobile, API |
| Cliente (Kiko)                               | `cliente.maria@clinica-g08.test`     | `Demo-Xc5FB7IPwz#26` | Mobile, API |
| Cliente (Luna, sem NIF)                      | `cliente.rui@clinica-g08.test`       | `Demo-uZlN9Pvksl#26` | Mobile, API |

## 3. Como entrar

- **Web:** abrir o endereço do frontend web e entrar com uma conta de funcionário.
- **Mobile:** instalar o APK num emulador ou telemóvel Android (minSdk 26) e entrar com uma conta de Cliente. As contas de funcionário são recusadas na aplicação móvel.
- **API:** no Swagger, «POST /auth/login» → copiar o `token` → **Authorize** → `Bearer <token>`.
- Se o primeiro pedido demorar, repetir: os planos gratuitos adormecem a aplicação e pausam a base de dados.
