<div align="center">
  <img src="docs/assets/motum_logo.webp" alt="Logo do Motum" width="112" />

  <h1>Motum</h1>

  <p>
    <strong>Aplicativo Android offline-first de fichas técnicas automotivas verificadas por fonte e genealogia mecânica.</strong>
  </p>

  <p>
    <img src="https://img.shields.io/badge/Status-Alpha-7F52FF?style=flat-square" alt="Status: Alpha" />
    <img src="https://img.shields.io/badge/Kotlin-Nativo-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin" />
    <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
    <img src="https://img.shields.io/badge/Android-12%2B%20(API%2031)-3DDC84?style=flat-square&logo=android&logoColor=black" alt="Android 12+" />
    <a href="https://github.com/EuFellipeLima/motum-app-android/actions/workflows/ci.yml"><img src="https://img.shields.io/github/actions/workflow/status/EuFellipeLima/motum-app-android/ci.yml?branch=main&style=flat-square&label=CI" alt="Status do CI" /></a>
  </p>

  <p>
    <a href="README.md">English</a> · <strong>Português (BR)</strong>
  </p>
</div>

---

## Visão Geral

O **Motum** é um aplicativo Android nativo desenvolvido para entusiastas automotivos, estudantes de engenharia e mecânicos que buscam especificações técnicas confiáveis e referenciadas por fonte.

Além da ficha técnica tradicional, o Motum conecta montadoras, modelos, gerações, motores e plataformas compartilhadas em uma linhagem mecânica navegável — armazenada localmente no dispositivo para consulta instantânea mesmo sem internet.

> **Status do Projeto:** O Motum está em fase **Alpha**. O fluxo de navegação de veículos, fichas técnicas completas, sincronização offline do banco de dados, conversão dinâmica de unidades e visualizador de fotos em tela cheia já estão implementados. As abas **Motores** e **Plataformas** já aparecem na barra de navegação como *placeholders* e serão implementadas nas próximas versões.

---

## Capturas de Tela

<table>
  <tr>
    <th align="center">Montadoras</th>
    <th align="center">Ficha Técnica</th>
    <th align="center">Visualizador</th>
    <th align="center">Unidades</th>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/pt/motum_brands_dark_pt.webp" alt="Grade de montadoras em tema escuro" width="210" /></td>
    <td align="center"><img src="docs/screenshots/pt/motum_specs_header_dark_pt.webp" alt="Cabeçalho da ficha técnica do Audi A3 8V com carrossel em tema escuro" width="210" /></td>
    <td align="center"><img src="docs/screenshots/pt/motum_specs_viewer_dark_pt.webp" alt="Visualizador em tela cheia com créditos e licença Creative Commons" width="210" /></td>
    <td align="center"><img src="docs/screenshots/pt/motum_settings_unit_modal_dark_pt.webp" alt="Modal de seleção de unidades em tema escuro" width="210" /></td>
  </tr>
</table>

<details>
  <summary><strong>Layout para Tablet e Telas Adicionais (Tema Escuro)</strong></summary>
  <br />
  <table>
    <tr>
      <th align="center">Tablet — Cabeçalho da Ficha</th>
      <th align="center">Tablet — Cards Técnicos</th>
    </tr>
    <tr>
      <td align="center"><img src="docs/screenshots/pt/motum_specs_header_tablet_dark_pt.webp" alt="Layout adaptativo em tablet com barra lateral e cabeçalho da ficha" width="420" /></td>
      <td align="center"><img src="docs/screenshots/pt/motum_specs_cards_tablet_dark_pt.webp" alt="Grade adaptativa de cards técnicos em tablet" width="420" /></td>
    </tr>
  </table>
  <br />
  <table>
    <tr>
      <th align="center">Motor e Desempenho</th>
      <th align="center">Chassi e Freios</th>
      <th align="center">Linhagem e Fontes</th>
      <th align="center">Ajustes</th>
    </tr>
    <tr>
      <td align="center"><img src="docs/screenshots/pt/motum_specs_cards_1_dark_pt.webp" alt="Cards de mecânica e desempenho do motor" width="210" /></td>
      <td align="center"><img src="docs/screenshots/pt/motum_specs_cards_3_dark_pt.webp" alt="Cards de chassi e freios" width="210" /></td>
      <td align="center"><img src="docs/screenshots/pt/motum_specs_cards_5_dark_pt.webp" alt="Cards de linhagem do veículo e fontes verificadas" width="210" /></td>
      <td align="center"><img src="docs/screenshots/pt/motum_settings_1_dark_pt.webp" alt="Tela de ajustes de aparência e unidades" width="210" /></td>
    </tr>
  </table>
</details>

<details>
  <summary><strong>Capturas em Tema Claro</strong></summary>
  <br />
  <table>
    <tr>
      <th align="center">Montadoras</th>
      <th align="center">Ficha Técnica</th>
      <th align="center">Visualizador</th>
      <th align="center">Unidades</th>
    </tr>
    <tr>
      <td align="center"><img src="docs/screenshots/pt/motum_brands_light_pt.webp" alt="Grade de montadoras em tema claro" width="210" /></td>
      <td align="center"><img src="docs/screenshots/pt/motum_specs_header_light_pt.webp" alt="Cabeçalho da ficha técnica do Audi A3 8V com carrossel em tema claro" width="210" /></td>
      <td align="center"><img src="docs/screenshots/pt/motum_specs_viewer_light_pt.webp" alt="Visualizador em tela cheia em tema claro" width="210" /></td>
      <td align="center"><img src="docs/screenshots/pt/motum_settings_unit_modal_light_pt.webp" alt="Modal de seleção de unidades em tema claro" width="210" /></td>
    </tr>
  </table>
  <br />
  <table>
    <tr>
      <th align="center">Tablet — Cabeçalho da Ficha</th>
      <th align="center">Tablet — Cards Técnicos</th>
    </tr>
    <tr>
      <td align="center"><img src="docs/screenshots/pt/motum_specs_header_tablet_light_pt.webp" alt="Cabeçalho da ficha técnica em tablet no tema claro" width="420" /></td>
      <td align="center"><img src="docs/screenshots/pt/motum_specs_cards_tablet_light_pt.webp" alt="Cards técnicos em tablet no tema claro" width="420" /></td>
    </tr>
  </table>
</details>

<sub>*Fotos do veículo exibidas nas capturas (Audi A3 8V) por Damian B Oh, sob licença [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/), via Wikimedia Commons (redimensionadas e convertidas para WebP).*</sub>

---

## Principais Recursos

- **Banco Offline-First e Sincronização Remota:** Persistência local com Room, download remoto com estágios de progresso, changelog expansível, limpeza de arquivos temporários e **trava de compatibilidade de schema** para evitar conflitos entre versões do app e do banco.
- **Fichas Técnicas Estruturadas:** Detalhamento de mecânica do motor, potência e torque por combustível, desempenho, transmissão, dimensões, geometria off-road, chassi e freios (com indicação de opcionais de fábrica), consumo, emissões e fontes primárias.
- **Linhagem Interativa de Gerações:** Navegação direta entre gerações antecessoras e sucessoras a partir da própria ficha técnica.
- **Conversão Dinâmica de Unidades e i18n:** Conversão instantânea em 11 categorias de medida (potência, torque, pressão, velocidade, temperatura, peso, distância, dimensões, cilindrada, economia de combustível e volume) com formatação decimal respeitando o locale e tradução completa em **Português (BR)** e **Inglês**.
- **UI Adaptativa em Material 3:** Layout ajustado para smartphones (retrato e paisagem) e tablets/dobráveis (`WideNavigationRail` + `LazyVerticalStaggeredGrid`), com suporte a temas Claro, Escuro e Sistema.
- **Carrossel e Visualizador em Tela Cheia:** Carrossel Material 3 com Coil 3, skeleton loading, paginação horizontal, gesto vertical de dispensa com bloqueio de eixo e atribuição clicável de licença e fonte original.

---

## Stack & Arquitetura

| Categoria | Tecnologia |
| :--- | :--- |
| **Linguagem** | Kotlin |
| **UI & Design System** | Jetpack Compose, Material 3 (Expressive), Navigation Compose |
| **Arquitetura** | MVVM com fluxo unidirecional de estado (`StateFlow` / Coroutines) |
| **Persistência Local** | Room (SQLite) |
| **Serialização e Rede** | Retrofit, OkHttp, Moshi |
| **Carregamento de Imagens** | Coil 3 (`coil-compose`, `coil-network-okhttp`) |
| **Alvos do SDK** | Min SDK 31 (Android 12) · Target SDK 37 (Android 17) |

---

## Repositórios Relacionados

O ecossistema Motum é dividido em três repositórios para manter código do aplicativo, dados técnicos e arquivos de mídia desacoplados sob licenças adequadas:

| Repositório | Finalidade | Licença |
| :--- | :--- | :--- |
| **motum-app-android** *(este repo)* | Cliente Android nativo | Source-available (ver [LICENSE](LICENSE)) |
| **[motum-db](https://github.com/EuFellipeLima/motum-db)** | Base de dados verificada de veículos, motores e plataformas | [CC BY-NC-SA 4.0](https://creativecommons.org/licenses/by-nc-sa/4.0/) |
| **[motum-media](https://github.com/EuFellipeLima/motum-media)** | Pipeline de imagens e manifestos de fotos de veículos | Scripts: [Apache-2.0](https://www.apache.org/licenses/LICENSE-2.0) · Fotos: licença individual por arquivo |

---

## Roadmap

- [x] Banco Room offline (Schema v2) e atualizador remoto com guarda de compatibilidade
- [x] Fluxo Montadoras → Modelos → Gerações → Ficha Técnica
- [x] Navegação interativa por linhagem de gerações
- [x] Conversão dinâmica de unidades e localização completa PT-BR / EN
- [x] Carrossel de fotos Material 3 e visualizador em tela cheia com atribuição CC
- [x] Layouts adaptativos para celular e tablet
- [ ] Leitura dinâmica do manifesto remoto de imagens e cache local no Room
- [ ] Abas dedicadas de **Motores** e **Plataformas**
- [ ] Busca global e comparador lado a lado de veículos

---

## Como Compilar Localmente

### Pré-requisitos
- Android Studio (versão estável mais recente)
- JDK 17+
- Android SDK 37

### Passos
```bash
git clone https://github.com/EuFellipeLima/motum-app-android.git
cd motum-app-android
./gradlew assembleDebug
```

> **Nota sobre Assets Proprietários:** As logotipos de montadoras ficam isoladas em um submódulo privado por questões de marca registrada. O script do Gradle detecta a ausência do diretório e compila normalmente — a interface aplica automaticamente um fallback com monogramas estilizados no lugar das logos.

---

## Contribuições

Relatos de bugs, sugestões de UI/UX e melhorias de código são bem-vindos (para correções em fichas técnicas, abra um PR em [motum-db](https://github.com/EuFellipeLima/motum-db) informando a fonte primária):

1. Faça um fork do repositório.
2. Crie uma branch para sua alteração (`git checkout -b feat/sua-alteracao`).
3. Faça commits seguindo o padrão Conventional Commits.
4. Abra um Pull Request descrevendo a mudança.

Ao contribuir com este repositório, você concorda com os termos de contribuição descritos em [LICENSE](LICENSE).

---

## Licença

Copyright © 2026 Fellipe Lima.

O código-fonte deste repositório é **source-available** para fins educacionais, avaliação técnica/portfólio e colaboração. O uso comercial, redistribuição ou venda deste software (ou derivados) não é permitido sem autorização prévia por escrito. Consulte o arquivo [LICENSE](LICENSE) para os termos completos.

> **Mídia de Terceiros:** As capturas em `docs/screenshots/` incluem fotos de veículos de terceiros sob suas próprias licenças (veja a legenda em [Capturas de Tela](#capturas-de-tela)); a licença deste repositório não se aplica a elas.
