# Библиотека книг (JavaFX + JSON)

Десктопное приложение для учёта домашней библиотеки: список книг, карточка
книги, прогресс чтения, обложки по URL, поиск и фильтры. Данные хранятся
в JSON, обложки кэшируются локально. Рассчитано на несколько сотен книг
(до ~1000) — фильтрация в памяти, без базы данных.

---

## Содержание

1. [Возможности](#возможности)
2. [Требования](#требования)
3. [Структура проекта](#структура-проекта)
4. [Сборка и запуск](#сборка-и-запуск)
   - [Запуск из IDE](#запуск-из-ide)
   - [Запуск через Maven](#запуск-через-maven)
   - [Сборка исполняемого JAR](#сборка-исполняемого-jar)
   - [Сборка «толстого» JAR (fat jar)](#сборка-толстого-jar-fat-jar)
   - [Запуск без IDE и консоли](#запуск-без-ide-и-консоли)
5. [Как пользоваться](#как-пользоваться)
6. [Где хранятся данные](#где-хранятся-данные)
7. [Формат JSON](#формат-json)
8. [Частые проблемы](#частые-проблемы)

---

## Возможности

- Список книг в таблице: название, автор, категории, прогресс.
- **Автоматический горизонтальный прогресс-бар**: длина = `прочитано / всего страниц`.
- Карточка книги: обложка, название, автор, категории, формат, даты.
- Добавление, редактирование, удаление книг.
- Обложка по URL с фоновой загрузкой и локальным кэшем (работает офлайн).
- Поиск по названию/автору, фильтр по категории и формату, «только прочитанные».
- Авто-логика: если `прочитано >= всего`, книга помечается прочитанной и
  ставится дата окончания.
- Атомарное сохранение JSON (tmp-файл + `ATOMIC_MOVE`) — данные не теряются
  при сбое.

---

## Требования

| Компонент | Версия |
|---|---|
| JDK | **17+** (в `pom.xml` указано 17) |
| Maven | 3.8+ |
| JavaFX | 21.0.2 (подтягивается Maven-ом, отдельно ставить не нужно) |
| Интернет | только для первой загрузки обложек по URL |

> JavaFX **не входит** в JDK с Java 11. Он подключён как зависимость
> `org.openjfx:javafx-controls` / `javafx-fxml` — Maven скачает его сам.

---

## Структура проекта

library/
├── pom.xml
├── README.md
└── src/
└── main/
├── java/
│ └── com/example/library/
│ ├── Main.java # точка входа (JavaFX Application)
│ ├── model/
│ │ └── Book.java # модель книги + вычисляемый прогресс
│ ├── storage/
│ │ └── BookStorage.java # загрузка/сохранение JSON, кэш обложек
│ └── ui/
│ └── MainController.java # вся логика экрана (FXML-контроллер)
└── resources/
└── com/example/library/
└── main.fxml # разметка экрана


**Правило Maven:** путь папки = имя пакета. Файл
`src/main/java/com/example/library/model/Book.java` содержит
`package com.example.library.model;`.

---

## Сборка и запуск

### Запуск из IDE

**IntelliJ IDEA**
1. `File → Open` → выбрать **папку** `library` (где лежит `pom.xml`).
2. Дождаться импорта Maven (прогресс внизу). Если не импортировался:
   правый клик по `pom.xml` → **Add as Maven Project**.
3. Открыть `Main.java` → правый клик → **Run 'Main.main()'**.

**Eclipse**
1. `File → Import → Maven → Existing Maven Projects`.
2. Выбрать папку `library` → `Finish`.
3. Правый клик по `Main.java` → `Run As → Java Application`.

**VS Code**
1. Расширения: **Extension Pack for Java**, **JavaFX Support** (опционально).
2. `File → Open Folder` → папка `library`.
3. Открыть `Main.java` → `Run`.

### Запуск через Maven

```bash
mvn clean javafx:run
```
Плагин javafx-maven-plugin уже настроен в pom.xml, mainClass указан.

Сборка исполняемого JAR
Обычная сборка (JAR без зависимостей — только для проверки компиляции):

```bash
mvn clean package
```

Результат: target/library-1.0-SNAPSHOT.jar. Сам по себе не запустится —
JavaFX и Gson не входят в него. Для запуска нужен fat jar (ниже).

Сборка «толстого» JAR (fat jar)
Чтобы получить самодостаточный JAR (JavaFX + Gson внутри), добавьте в
pom.xml в секцию <build><plugins> плагин maven-shade-plugin:

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-shade-plugin</artifactId>
    <version>3.5.1</version>
    <executions>
        <execution>
            <phase>package</phase>
            <goals><goal>shade</goal></goals>
            <configuration>
                <transformers>
                    <transformer implementation="org.apache.maven.plugins.shade.resource.ManifestResourceTransformer">
                        <mainClass>com.example.library.Main</mainClass>
                    </transformer>
                </transformers>
                <!-- JavaFX-модули требуют исключить подписи -->
                <filters>
                    <filter>
                        <artifact>*:*</artifact>
                        <excludes>
                            <exclude>META-INF/*.SF</exclude>
                            <exclude>META-INF/*.DSA</exclude>
                            <exclude>META-INF/*.RSA</exclude>
                        </excludes>
                    </filter>
                </filters>
            </configuration>
        </execution>
    </executions>
</plugin>
```

Собрать:

bash
mvn clean package
Результат: target/library-1.0-SNAPSHOT.jar — со всеми зависимостями.

⚠️ JavaFX в fat jar — особый случай. JavaFX содержит нативные
библиотеки под каждую ОС. Универсальный fat jar, который запустится и на
Windows, и на Linux, и на macOS, собрать сложно. Если приложение нужно
только для одной ОС — fat jar сработает. Если нужна переносимость —
используйте jpackage (см. ниже).

Запуск без IDE и консоли
Windows — создайте рядом с jar файл run.bat:

```bat
@echo off
cd /d "%~dp0"
javaw -jar "library-1.0-SNAPSHOT.jar"
```

Двойной клик по run.bat → запуск. Для GUI-приложения javaw (без окна
консоли). Ярлык: правый клик по run.bat → «Отправить → Рабочий стол».

macOS — файл run.command рядом с jar:

```bash
#!/bin/bash
cd "$(dirname "$0")"
java -jar "library-1.0-SNAPSHOT.jar"
```

Один раз: chmod +x run.command. Дальше — двойной клик.

Linux — run.sh аналогично + chmod +x. Либо .desktop-файл для меню.

Нативное приложение без установленной Java (JDK 14+):

```bash
jpackage --input target --main-jar library-1.0-SNAPSHOT.jar \
         --main-class com.example.library.Main \
         --name Library --type app-image
```

Получится папка с исполняемым файлом, внутри — JRE и JavaFX. Двойной клик,
Java на машине не нужна.

Как пользоваться
Главный экран

┌──────────────────────────────────────────────────────────────┐
│ [Поиск........] [Категория ▼] [Формат ▼] [✓ Прочитанные]     │
│                                    [+ Добавить] [Удалить]    │
├───────────────────────────┬──────────────────────────────────┤
│ Таблица книг              │  Карточка книги                  │
│  Название | Автор | ...   │  [обложка] Название, автор       │
│  ...                      │  Прогресс: ████████░░ 75%        │
│                           │  Поля формы + [Сохранить]        │
└───────────────────────────┴──────────────────────────────────┘
Добавить книгу
Нажать «+ Добавить» — форма справа очищается.

Заполнить поля:

Название (обязательно), Автор

Всего страниц, Прочитано — прогресс-бар пересчитывается
сразу при вводе

Добавлена, Начал читать, Закончил — даты

Прочитана — чекбокс (ставится автоматически, если
прочитано >= всего)

Обложка (URL) — вставить ссылку; превью подгрузится при уходе
фокуса с поля

Категории — через запятую (художественное, фантастика)

Формат — бумажная / электронная / аудио

Нажать «Сохранить» — книга появляется в таблице, JSON перезаписан.

Редактировать книгу
Кликнуть по строке в таблице — форма справа заполняется данными.

Изменить поля.

«Сохранить» — изменения применяются к той же книге.

Удалить книгу
Выбрать строку в таблице.

«Удалить» → подтвердить в диалоге.

Поиск и фильтры
Поиск — по названию и автору, подстрока без регистра, на лету.

Категория / Формат — выпадающие списки, значение «Все» = без фильтра.

Только прочитанные — чекбокс.

Все фильтры комбинируются. На 400 книгах работает мгновенно.

Прогресс-бар
Длина = прочитано / всего страниц, считается автоматически.

Отображается в двух местах: колонка «Прогресс» в таблице и крупный бар
в карточке.

В JSON поле progress не хранится — вычисляется из двух чисел.

Где хранятся данные
Всё лежит в домашней папке пользователя:

text
~/.library-app/
├── library.json            # все книги (метаданные)
└── media/
    └── covers/             # кэш обложек (по хэшу URL)
        ├── 1a2b3c4d.img
        └── ...
ОС	Путь
Windows	C:\Users\<имя>\.library-app\
macOS	/Users/<имя>/.library-app/
Linux	/home/<имя>/.library-app/
Почему снаружи JAR: JAR — read-only архив, а данные должны меняться.
JSON и обложки — изменяемые файлы в файловой системе. Это стандартный
подход (см. «JAR — это .exe, а не папка для данных»).

Резервная копия = скопировать папку ~/.library-app/. Восстановление =
вернуть папку на место.

Сброс = удалить ~/.library-app/ (приложение создаст пустую при
следующем запуске).

Формат JSON
library.json — массив объектов. Пример записи:

```json
[
  {
    "id": "3f2a1b4c-...",
    "title": "Атлант расправил плечи",
    "author": "Айн Рэнд",
    "totalPages": 1136,
    "pagesRead": 1136,
    "addedDate": "2025-04-15",
    "read": true,
    "startDate": "2014-12-01",
    "endDate": "2014-12-01",
    "type": "Книга",
    "coverUrl": "https://ir.ozone.ru/s3/multimedia-1-z/wc1000/7140849407.jpg",
    "coverFile": "media/covers/1a2b3c4d.img",
    "categories": ["художественное"],
    "format": "бумажная"
  }
]
```

Поле	Тип	Примечание
id	string	UUID, генерируется автоматически
title	string	Название (обязательно)
author	string	Автор
totalPages	int	Всего страниц
pagesRead	int	Прочитано (не больше totalPages)
addedDate	string (ISO)	YYYY-MM-DD или null
read	boolean	Прочитана
startDate / endDate	string (ISO)	YYYY-MM-DD или null
type	string	Книга по умолчанию
coverUrl	string	URL обложки
coverFile	string	Относительный путь к кэшу (заполняется автоматически)
categories	string[]	Категории/теги
format	string	бумажная / электронная / аудио
Поле progress отсутствует намеренно — оно вычисляется как
pagesRead / totalPages. Если нужен HTML-экспорт для Obsidian:

```java
String html = String.format("<progress max=%d value=%d></progress>",
                            book.getTotalPages(), book.getPagesRead());
```

Частые проблемы
Проблема	Причина	Решение
package ... does not correspond to file path	путь папки ≠ package	переместить файл или поправить package
cannot resolve symbol на javafx.*	не подтянулись зависимости	Maven → Reload, проверить pom.xml
JavaFX runtime components are missing при java -jar	обычный jar без JavaFX	собрать fat jar (shade) или запускать mvn javafx:run
invalid target release: 17	JDK в IDE старее	File → Project Structure → SDK = 17+
Кракозябры в русском	кодировка	UTF-8 в pom.xml + Settings → Editor → File Encodings
Обложка не грузится	нет сети / сайт отдаёт 403	подгрузится при следующей попытке; проверьте URL в браузере
Приложение не стартует двойным кликом по jar	нет ассоциации / нет JavaFX	использовать run.bat / jpackage
Данные пропали	повреждён JSON	восстановить из бэкапа ~/.library-app/
Лицензия
Учебный/личный проект. Используйте свободно.

---

## Что дальше

TODO дополнить README:

- разделом **«Скриншоты»** (с placeholder-ами),
- инструкцией по **`jpackage`** под конкретную ОС (Windows `.exe` / macOS `.app` / Linux `.deb`),
- разделом **«Экспорт в HTML для Obsidian»** (генерация `<progress max=... value=...>`),
- или **CONTRIBUTING / CHANGELOG**.

## Чек-лист запуска

Чтобы через месяц не вспоминать, где лежит JSON и почему консоль выглядит «шумной»:

«Запускать через mvn clean javafx:run».
«Данные хранятся в ~/.library-app/library.json».
«Обложки кэшируются в ~/.library-app/media/covers».
Это отлично ложится в твою систему заметок по проектам.
Зафиксировать в .gitignore папку .library-app. Поскольку данные пользователя лежат вне проекта, эту папку (или хотя бы её содержимое) лучше не коммитить в Git. В .gitignore добавь:

.library-app/
Так ты случайно не зальёшь личные данные на GitHub и не будешь путаться в конфликтах при работе с разными машинами.

Собрать мини-FAQ по ошибкам. Учитывая твои прошлые запросы про FAQ по Java, можно прямо в README или в отдельной заметке Obsidian зафиксировать:

NullPointerException в фильтрах → причина: null в полях книги → решение: проверки перед .toLowerCase() и .contains().
Обложка не грузится → причина: защита CDN → решение: использовать Open Library / сохранять локально.
Это будет твой личный «справочник по багам» для этого проекта.
Обновить pom.xml ради чистоты логов. Если хочешь, чтобы в консоли не мелькали предупреждения про Unsafe и System::load, можно добавить в конфиг плагина javafx:

```xml
<configuration>
<options>
<option>--enable-native-access=javafx.graphics</option>
</options>
</configuration>
```

Предупреждения уйдут, и лог станет чище — это удобно при отладке новых фич.
