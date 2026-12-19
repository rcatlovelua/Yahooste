# Yahoostee

<p align="center">
  <img width="180" alt="Yahoostee logo" src="https://raw.githubusercontent.com/rcatlovelua/Yahooste/refs/heads/main/.not-for-mod-srcc/Yahoostee.png">
</p>

<p align="center">
  <img width="100%" alt="Yahoostee banner" src="https://raw.githubusercontent.com/rcatlovelua/Yahooste/refs/heads/main/.not-for-mod-srcc/banner.png">
</p>

<p align="center">
  <b>A lightweight Minecraft chat helper for reusable text, coordinates and macros.</b>
</p>

<p align="center">
  <a href="#features">Features</a> ·
  <a href="#installation">Installation</a> ·
  <a href="#usage">Usage</a> ·
  <a href="#supported-versions">Supported versions</a>
</p>

<details open>
<summary><b>🇬🇧 English Description</b></summary>

Yahoostee is a small client-side Minecraft mod that adds a convenient panel to the in-game chat. It helps you paste frequently used messages and coordinates without typing them again and again.

Open the chat and the panel appears in the bottom-right corner. Choose an action and Yahoostee inserts the selected text into the chat input — you can review and send it yourself.

### Features

- **Quick text paste** — enter custom text and insert it into chat with one click.
- **Coordinate tools** — save your current position, paste saved coordinates, or insert your current coordinates.
- **Nether coordinate conversion** — when saving a position outside the Nether, X and Z are divided by 8 to get Nether coordinates.
- **Reusable macros** — create up to five macros for text, saved coordinates, or your current position.
- **Persistent storage** — saved coordinates and macros are stored locally and loaded again when you reopen the game.
- **Localized interface** — English and Russian translations.
- **Update and announcement checks** — the mod can notify you about a newer build and Wondayss announcements when you join a server.

### Installation

1. Install **Fabric Loader** for a Minecraft version supported by the build you want to use.
2. Install the matching **Fabric API**.
3. Put the Yahoostee JAR into your Minecraft `mods` folder.
4. Launch the game and open chat with **T**.

### Usage

The panel is displayed whenever the in-game chat is open.

| Control | What it does |
| --- | --- |
| Custom text field | Enter a message you want to reuse. |
| Coordinates field | View or edit the coordinates you want to paste. |
| Save position | Save your current position. In the Overworld, X and Z are converted to Nether coordinates. |
| Paste saved coords | Insert the saved coordinates into the chat input. |
| Paste current position | Insert your current X, Y and Z coordinates. |
| Paste text from field | Insert the custom text into the chat input. |
| Text / Coords / Position macro | Create a reusable macro of the selected type. |
| Macro button | Insert the saved macro's content into the chat input. |
| ✕ | Delete the selected macro. |

Yahoostee does **not** send messages automatically. Its buttons fill the chat input, so you stay in control of what gets sent.

Up to **5 macros** can be stored. Their data is saved in the Minecraft game directory:

- `yahoostee_macros.txt` — saved macros.
- `yahoostee_nether_coords.txt` — saved coordinates.

### Languages

The interface follows Minecraft's selected language:

- English (`en_us`)
- Русский (`ru_ru`)

### Supported versions

| Minecraft | Loader | Yahoostee build |
| --- | --- | --- |
| 1.21.11 | Fabric | 1.3 |
| 26.2 | Fabric | 1.3 port |

The 26.2 build is maintained in a separate branch. Make sure to download the JAR built for your Minecraft version.

### Screenshots

<p align="center">
  <img width="100%" alt="Yahoostee chat panel" src="https://github.com/rcatlovelua/Yahooste/blob/main/.not-for-mod-srcc/image.png?raw=true">
</p>

</details>

<details>
<summary><b>🇷🇺 Описание на русском</b></summary>

Yahoostee — небольшой клиентский мод для Minecraft, который добавляет удобную панель в игровой чат. С его помощью можно быстро вставлять часто используемый текст и координаты, не набирая их каждый раз вручную.

Открой чат клавишей **T** — панель появится в правом нижнем углу. Выбери нужное действие, и Yahoostee вставит текст в поле чата. Отправлять сообщение ты будешь самостоятельно.

### Возможности

- **Быстрая вставка текста** — введи свой текст и вставляй его в чат одним нажатием.
- **Работа с координатами** — сохраняй текущую позицию, вставляй сохранённые координаты или текущие координаты.
- **Перевод координат в Незер** — при сохранении позиции вне Незера значения X и Z делятся на 8.
- **Повторно используемые макросы** — создавай до пяти макросов для текста, сохранённых координат или текущей позиции.
- **Сохранение данных** — координаты и макросы хранятся локально и загружаются при следующем запуске игры.
- **Локализация интерфейса** — доступны русский и английский языки.
- **Проверка обновлений и объявлений** — при подключении к серверу мод может сообщить о новой сборке или объявлении Wondayss.

### Установка

1. Установи **Fabric Loader** для нужной версии Minecraft.
2. Установи подходящую версию **Fabric API**.
3. Помести JAR-файл Yahoostee в папку Minecraft `mods`.
4. Запусти игру и открой чат клавишей **T**.

### Использование

Панель отображается при открытом игровом чате.

| Элемент | Что делает |
| --- | --- |
| Поле кастомного текста | Позволяет ввести сообщение для повторного использования. |
| Поле координат | Позволяет посмотреть или изменить координаты для вставки. |
| Записать позицию | Сохраняет текущую позицию. В Верхнем мире X и Z делятся на 8 для координат Незера. |
| Вставить коорд. | Вставляет сохранённые координаты в поле чата. |
| Вставить позицию | Вставляет текущие координаты X, Y и Z. |
| Вставить текст из поля | Вставляет кастомный текст в поле чата. |
| Макрос «Текст / Коорд. / Позиция» | Создаёт макрос выбранного типа. |
| Кнопка макроса | Вставляет содержимое сохранённого макроса в поле чата. |
| ✕ | Удаляет выбранный макрос. |

Yahoostee **не отправляет сообщения автоматически**. Кнопки только вставляют текст в поле чата — ты сам решаешь, отправлять его или нет.

Можно сохранить до **5 макросов**. Данные находятся в папке игры Minecraft:

- `yahoostee_macros.txt` — сохранённые макросы.
- `yahoostee_nether_coords.txt` — сохранённые координаты.

### Языки

Интерфейс использует выбранный в Minecraft язык:

- Русский (`ru_ru`)
- English (`en_us`)

### Поддерживаемые версии

| Minecraft | Загрузчик | Версия Yahoostee |
| --- | --- | --- |
| 1.21.11 | Fabric | 1.3 |
| 26.2 | Fabric | порт 1.3 |

Сборка для Minecraft 26.2 поддерживается в отдельной ветке. Скачивай JAR именно для своей версии Minecraft.

### Скриншоты

<p align="center">
  <img width="100%" alt="Панель Yahoostee в чате Minecraft" src="https://github.com/rcatlovelua/Yahooste/blob/main/.not-for-mod-srcc/image.png?raw=true">
</p>

</details>

---

## Project notes

Yahoostee is a hobby project. Contributions, bug reports and suggestions are welcome.

- Repository: https://github.com/rcatlovelua/Yahooste
- Website and announcements: https://wondayss.fun/yahoostee

*The name Yahoostee is a mix of “Yahoo” and “Paste”.*

> [!CAUTION]
> Dear Modrinth moderators: the source code for the Minecraft 26.2 port is maintained in a separate branch.
