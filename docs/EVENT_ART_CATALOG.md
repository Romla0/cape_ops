# CAPE OPS — полный каталог событий и заданий для арта

Актуальная база: Android 2.5.0. Минимальный комплект: 20 иллюстраций заданий. Для более выразительных итогов можно дополнительно сделать варианты успеха / частичного результата / провала. Портреты героев и боссов не нужно встраивать в арт события: один вызов может выполнить разный состав.

Формат: PNG, 1536×864 или 1920×1080, 16:9. Композиция читается и при уменьшении. Названия файлов ниже уже согласованы с загрузчиком ресурсов. Класть в `app/src/main/res/drawable-nodpi/`. Базовое изображение используется в описании и как запасной вариант для итога. Варианты итогов: `_success`, `_partial`, `_failure` перед `.png`. Для второго этапа: `_stage2`, затем при необходимости суффикс итога.

В первом районе требования учебные, травмы на обычных заданиях исключены, двухэтапные операции отложены до следующих районов. Сложность дальше определяется районом. Художественный масштаб не должен заставлять учебный вызов выглядеть как конец света.

## 20 основных событий

### 01. Заложники в банке
- ID источника: `mission_0`. Файл: `event_hostages_bank.png`.
- Тип: Обычное. Ключевая характеристика: Сила. Условия: Особых условий нет.
- Задача: Выведите посетителей из банка, пока охрана удерживает вход.
- Успех: Все заложники выведены из банка. Группа захвата передала преступников полиции.
- Частичный результат: Часть заложников эвакуирована. Остальные остаются в здании; полиция продолжает переговоры.
- Провал: Эвакуация сорвана. Заложники остаются в банке, полиция удерживает периметр.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. Interior of a city bank under siege, frightened civilians sheltering behind counters, broken glass, a blocked front entrance, police lights outside, an evacuation path. Keep the key action in the central safe area and leave quiet margins for the game interface.

**Варианты:** успех — задача явно решена и люди в безопасности; частичный — видна спасённая часть и оставшаяся проблема; провал — угроза сохраняется, герои отступили. Не изображать гибель людей, если текст исхода её не утверждает.

### 02. Короткое замыкание
- ID источника: `mission_1`. Файл: `event_short_circuit.png`.
- Тип: Срочное. Ключевая характеристика: Ловкость. Условия: Электрические поля.
- Задача: Отключите повреждённую электросеть до повторного разряда.
- Успех: Повреждённый участок обесточен. Повторный разряд предотвращён, движение восстановлено.
- Частичный результат: Опасный участок отключён, но часть квартала осталась без света. Ремонт продолжат городские службы.
- Провал: Повреждение не изолировано. Новые разряды остановили движение, район обесточивают целиком.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. Elevated electric transit line at night, damaged overhead cables throwing cyan and amber sparks, a stopped commuter train, emergency isolation switches. Keep the key action in the central safe area and leave quiet margins for the game interface.

**Варианты:** успех — задача явно решена и люди в безопасности; частичный — видна спасённая часть и оставшаяся проблема; провал — угроза сохраняется, герои отступили. Не изображать гибель людей, если текст исхода её не утверждает.

### 03. Патруль складов
- ID источника: `mission_2`. Файл: `event_warehouse_patrol.png`.
- Тип: Патруль. Ключевая характеристика: Интеллект. Условия: Стелс.
- Задача: Проверьте склады и найдите источник ночных тревог. Патруль не вызывает травм при провале.
- Успех: Источник тревог найден. Незаконный проход перекрыт, склады снова под охраной.
- Частичный результат: Проверена часть складов. Подозрительный след найден, но источник всех тревог не установлен.
- Провал: Источник тревог не найден. Подозреваемые ушли, склады остаются под усиленным наблюдением.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. Quiet warehouse district at night, loading bays and stacked crates, a forced side door, surveillance lights and a suspicious trail between buildings. Keep the key action in the central safe area and leave quiet margins for the game interface.

**Варианты:** успех — задача явно решена и люди в безопасности; частичный — видна спасённая часть и оставшаяся проблема; провал — угроза сохраняется, герои отступили. Не изображать гибель людей, если текст исхода её не утверждает.

### 04. След контрабанды
- ID источника: `mission_3`. Файл: `event_smuggling_trail.png`.
- Тип: Два этапа. Ключевая характеристика: Харизма. Условия: Особых условий нет.
- Задача: Найдите тайник; затем перехватите организатора на второй точке.
- Успех: Контрабанда изъята, организатор задержан на второй точке. Канал поставок перекрыт.
- Частичный результат: Часть груза изъята, но организатор успел скрыться. Улики переданы следствию.
- Провал: Организатор ушёл вместе с грузом. Канал контрабанды продолжает работать.
- Первый этап: Тайник найден. Команда получила координаты организатора — нужен второй выезд.
- Первый этап, частично: Найден только след груза. Координаты второй точки неполные, продолжение будет сложнее.
- Дополнительный арт развязки: `event_smuggling_trail_stage2.png`.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A hidden contraband cache among shipping crates, discarded tracking equipment, a second getaway location visible across the docks. Keep the key action in the central safe area and leave quiet margins for the game interface.

**Варианты:** успех — задача явно решена и люди в безопасности; частичный — видна спасённая часть и оставшаяся проблема; провал — угроза сохраняется, герои отступили. Не изображать гибель людей, если текст исхода её не утверждает.

### 05. Обрушение перехода
- ID источника: `mission_4`. Файл: `event_collapsed_walkway.png`.
- Тип: Обычное. Ключевая характеристика: Стойкость. Условия: Подъём тяжестей.
- Задача: Укрепите переход и освободите людей под завалом.
- Успех: Переход укреплён. Все люди из-под завала переданы спасателям.
- Частичный результат: Часть людей освобождена, но конструкция всё ещё нестабильна. Спасатели продолжают работу.
- Провал: Подступиться к завалу не удалось. Переход закрыт, спасателям требуется дополнительная техника.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A partially collapsed pedestrian skybridge, bent steel supports, rubble and rescue equipment, a clear route to people trapped beneath the structure. Keep the key action in the central safe area and leave quiet margins for the game interface.

**Варианты:** успех — задача явно решена и люди в безопасности; частичный — видна спасённая часть и оставшаяся проблема; провал — угроза сохраняется, герои отступили. Не изображать гибель людей, если текст исхода её не утверждает.

### 06. Пожар в доках
- ID источника: `mission_5`. Файл: `event_dock_fire.png`.
- Тип: Срочное. Ключевая характеристика: Сила. Условия: Гроза, мокрое покрытие.
- Задача: Огонь приближается к топливным резервуарам. Счёт идёт на секунды.
- Успех: Огонь остановлен до топливных резервуаров. Работники выведены из опасной зоны.
- Частичный результат: Работники эвакуированы, но огонь повредил часть складов. Резервуары продолжают охлаждать.
- Провал: Пожар не локализован. Доки оцеплены, огонь угрожает топливным резервуарам.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. Industrial docks ablaze in a rainstorm, orange fire advancing toward fuel tanks, wet metal walkways, emergency hoses and evacuation routes. Keep the key action in the central safe area and leave quiet margins for the game interface.

**Варианты:** успех — задача явно решена и люди в безопасности; частичный — видна спасённая часть и оставшаяся проблема; провал — угроза сохраняется, герои отступили. Не изображать гибель людей, если текст исхода её не утверждает.

### 07. Поиск пропавшего
- ID источника: `mission_6`. Файл: `event_missing_contact.png`.
- Тип: Патруль. Ключевая характеристика: Ловкость. Условия: Особых условий нет.
- Задача: Осмотрите район и установите местонахождение пропавшего связного.
- Успех: Связной найден и доставлен в безопасное место. Его показания получены.
- Частичный результат: Маршрут связного установлен, но безопасно вывести его пока не удалось. Поиск продолжает полиция.
- Провал: Связной не найден. Время потеряно, его последнее местоположение больше не подтверждается.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A deserted urban block at dusk, a missing contact's abandoned belongings, clues leading through a narrow alley, searchlights and uneasy atmosphere. Keep the key action in the central safe area and leave quiet margins for the game interface.

**Варианты:** успех — задача явно решена и люди в безопасности; частичный — видна спасённая часть и оставшаяся проблема; провал — угроза сохраняется, герои отступили. Не изображать гибель людей, если текст исхода её не утверждает.

### 08. Перехват конвоя
- ID источника: `mission_7`. Файл: `event_convoy_intercept.png`.
- Тип: Два этапа. Ключевая характеристика: Интеллект. Условия: Особых условий нет.
- Задача: Остановите транспорт; затем обезвредьте опасный груз.
- Успех: Конвой остановлен, опасный груз обезврежен и передан специалистам.
- Частичный результат: Конвой остановлен, но часть опасного груза не удалось обезвредить. Участок остаётся оцепленным.
- Провал: Конвой прорвался. Опасный груз остаётся у противника.
- Первый этап: Конвой остановлен. Теперь нужно обезвредить опасный груз.
- Первый этап, частично: Конвой задержан, но груз повреждён. На втором этапе потребуется дополнительная осторожность.
- Дополнительный арт развязки: `event_convoy_intercept_stage2.png`.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. Armored cargo convoy blocked on an urban access road, hazardous cargo containers and a threatened transport escort, a safe perimeter. Keep the key action in the central safe area and leave quiet margins for the game interface.

**Варианты:** успех — задача явно решена и люди в безопасности; частичный — видна спасённая часть и оставшаяся проблема; провал — угроза сохраняется, герои отступили. Не изображать гибель людей, если текст исхода её не утверждает.

### 09. Захват лаборатории
- ID источника: `mission_8`. Файл: `event_laboratory_siege.png`.
- Тип: Обычное. Ключевая характеристика: Харизма. Условия: Свинцовая защита, стелс.
- Задача: Проникните в лабораторию и освободите сотрудников.
- Успех: Сотрудники освобождены, лаборатория возвращена под контроль охраны.
- Частичный результат: Часть сотрудников выведена. Захватчики удерживают один из лабораторных блоков.
- Провал: Сотрудников вывести не удалось. Захватчики продолжают удерживать лабораторию.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A high-tech laboratory occupied by armed intruders, scientists sheltering behind glass partitions, lead-lined research rooms and a stealth access route. Keep the key action in the central safe area and leave quiet margins for the game interface.

**Варианты:** успех — задача явно решена и люди в безопасности; частичный — видна спасённая часть и оставшаяся проблема; провал — угроза сохраняется, герои отступили. Не изображать гибель людей, если текст исхода её не утверждает.

### 10. Авария магистрали
- ID источника: `mission_9`. Файл: `event_transit_accident.png`.
- Тип: Срочное. Ключевая характеристика: Стойкость. Условия: Мокрое покрытие.
- Задача: Восстановите управление магистралью, не допустив столкновения.
- Успех: Управление восстановлено. Столкновение предотвращено, движение постепенно возобновляется.
- Частичный результат: Транспорт остановлен до столкновения, но автоматика не восстановлена. Линия закрыта для ремонта.
- Провал: Управление не восстановлено. Линия аварийно остановлена, участок серьёзно повреждён.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. An elevated transport interchange with failed traffic control, stalled trains and road vehicles, a dangerous near collision and emergency braking lights. Keep the key action in the central safe area and leave quiet margins for the game interface.

**Варианты:** успех — задача явно решена и люди в безопасности; частичный — видна спасённая часть и оставшаяся проблема; провал — угроза сохраняется, герои отступили. Не изображать гибель людей, если текст исхода её не утверждает.

### 11. Ночное наблюдение
- ID источника: `mission_10`. Файл: `event_night_surveillance.png`.
- Тип: Патруль. Ключевая характеристика: Сила. Условия: Стелс.
- Задача: Проследите за подозреваемыми, сохраняя дистанцию.
- Успех: Подозреваемые прослежены до тайника. Доказательства получены без раскрытия наблюдения.
- Частичный результат: Часть маршрута установлена, но наблюдение заметили. Следствие получило неполные сведения.
- Провал: Наблюдение раскрыто. Подозреваемые ушли и сменили маршрут.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. Nighttime rooftop surveillance overlooking suspicious people exchanging a package, shadowed alleys and long sight lines, subtle cyan city lights. Keep the key action in the central safe area and leave quiet margins for the game interface.

**Варианты:** успех — задача явно решена и люди в безопасности; частичный — видна спасённая часть и оставшаяся проблема; провал — угроза сохраняется, герои отступили. Не изображать гибель людей, если текст исхода её не утверждает.

### 12. Чёрный передатчик
- ID источника: `mission_11`. Файл: `event_black_transmitter.png`.
- Тип: Два этапа. Ключевая характеристика: Ловкость. Условия: Особых условий нет.
- Задача: Найдите передатчик; затем взломайте защиту узла связи.
- Успех: Узел связи взломан, передатчик отключён. Преступная сеть лишилась координации.
- Частичный результат: Передатчик заглушён ненадолго. Резервный канал противника продолжает работать.
- Провал: Защита узла устояла. Передатчик продолжает координировать атаки.
- Первый этап: Передатчик найден. Остаётся взломать защиту узла.
- Первый этап, частично: Место передатчика установлено, но охрана предупреждена. Взлом будет сложнее.
- Дополнительный арт развязки: `event_black_transmitter_stage2.png`.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A concealed illegal transmitter on an urban rooftop, black antenna arrays, shielded network cabinets and pulsing interference signals. Keep the key action in the central safe area and leave quiet margins for the game interface.

**Варианты:** успех — задача явно решена и люди в безопасности; частичный — видна спасённая часть и оставшаяся проблема; провал — угроза сохраняется, герои отступили. Не изображать гибель людей, если текст исхода её не утверждает.

### 13. Эвакуация стадиона
- ID источника: `mission_12`. Файл: `event_stadium_evacuation.png`.
- Тип: Обычное. Ключевая характеристика: Интеллект. Условия: Особых условий нет.
- Задача: Организуйте безопасный выход зрителей и сдержите панику.
- Успех: Все зрители выведены через безопасные выходы. Паника остановлена.
- Частичный результат: Основную часть зрителей вывели. В одном секторе ещё остаются люди, им помогают городские службы.
- Провал: Поток зрителей не удалось организовать. Проходы заблокированы, эвакуацию продолжают спасатели.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A crowded stadium being evacuated through bright emergency exits, blocked access gates, stewards guiding civilians and tension in the stands. Keep the key action in the central safe area and leave quiet margins for the game interface.

**Варианты:** успех — задача явно решена и люди в безопасности; частичный — видна спасённая часть и оставшаяся проблема; провал — угроза сохраняется, герои отступили. Не изображать гибель людей, если текст исхода её не утверждает.

### 14. Утечка реагента
- ID источника: `mission_13`. Файл: `event_reagent_leak.png`.
- Тип: Срочное. Ключевая характеристика: Харизма. Условия: Вода.
- Задача: Изолируйте утечку до заражения жилого квартала.
- Успех: Утечка изолирована до жилых домов. Зону передали специалистам по очистке.
- Частичный результат: Главный поток реагента перекрыт, но часть улиц загрязнена. Жителей временно эвакуируют.
- Провал: Утечка не изолирована. Реагент достиг жилой зоны, объявлена расширенная эвакуация.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A leaking industrial reagent pipe beside a residential neighborhood, contaminated water, glowing warning beacons and a portable containment barrier. Keep the key action in the central safe area and leave quiet margins for the game interface.

**Варианты:** успех — задача явно решена и люди в безопасности; частичный — видна спасённая часть и оставшаяся проблема; провал — угроза сохраняется, герои отступили. Не изображать гибель людей, если текст исхода её не утверждает.

### 15. Охрана свидетеля
- ID источника: `mission_14`. Файл: `event_witness_guard.png`.
- Тип: Патруль. Ключевая характеристика: Стойкость. Условия: Особых условий нет.
- Задача: Защитите свидетеля во время прохода через людную площадь.
- Успех: Свидетель доставлен в укрытие. Нападение отражено, показания сохранены.
- Частичный результат: Свидетель в безопасности, но нападавшие скрылись и раскрыли часть маршрута охраны.
- Провал: Маршрут охраны сорван. Свидетеля пришлось укрыть на месте; безопасная доставка не состоялась.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A public city square where a protected witness must cross safely, plainclothes escorts, suspicious figures in the crowd and several escape routes. Keep the key action in the central safe area and leave quiet margins for the game interface.

**Варианты:** успех — задача явно решена и люди в безопасности; частичный — видна спасённая часть и оставшаяся проблема; провал — угроза сохраняется, герои отступили. Не изображать гибель людей, если текст исхода её не утверждает.

### 16. Операция «Шлюз»
- ID источника: `mission_15`. Файл: `event_sluice_operation.png`.
- Тип: Два этапа. Ключевая характеристика: Сила. Условия: Вода, подъём тяжестей.
- Задача: Возьмите шлюз под контроль; затем восстановите автоматику.
- Успех: Шлюз под контролем, автоматика восстановлена. Угроза затопления снята.
- Частичный результат: Шлюз удержан вручную, но автоматика ещё не работает. Инженеры продолжают ремонт.
- Провал: Управление шлюзом потеряно. Вода продолжает поступать, опасную зону эвакуируют.
- Первый этап: Шлюз взят под контроль. Теперь нужно восстановить автоматику.
- Первый этап, частично: Шлюз удержан лишь частично. Автоматику придётся чинить под давлением воды.
- Дополнительный арт развязки: `event_sluice_operation_stage2.png`.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A massive flood-control sluice with failing machinery, rising water, heavy mechanical gates and damaged control consoles. Keep the key action in the central safe area and leave quiet margins for the game interface.

**Варианты:** успех — задача явно решена и люди в безопасности; частичный — видна спасённая часть и оставшаяся проблема; провал — угроза сохраняется, герои отступили. Не изображать гибель людей, если текст исхода её не утверждает.

### 17. Штурм небоскрёба
- ID источника: `mission_16`. Файл: `event_skyscraper_assault.png`.
- Тип: Обычное. Ключевая характеристика: Ловкость. Условия: Сверхлюди.
- Задача: Освободите верхние этажи захваченной башни.
- Успех: Верхние этажи освобождены. Захватчики обезврежены, люди спускаются в сопровождении спасателей.
- Частичный результат: Часть этажей освобождена. Противник всё ещё удерживает верхний блок здания.
- Провал: Прорыв не состоялся. Верхние этажи остаются под контролем захватчиков.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A glass skyscraper with occupied upper floors, shattered windows, civilians behind barricades and a dangerous vertical access route. Keep the key action in the central safe area and leave quiet margins for the game interface.

**Варианты:** успех — задача явно решена и люди в безопасности; частичный — видна спасённая часть и оставшаяся проблема; провал — угроза сохраняется, герои отступили. Не изображать гибель людей, если текст исхода её не утверждает.

### 18. Каскадный сбой
- ID источника: `mission_17`. Файл: `event_cascading_failure.png`.
- Тип: Срочное. Ключевая характеристика: Интеллект. Условия: Отключение электричества.
- Задача: Несколько городских систем отказали одновременно. Локализуйте первичный сбой.
- Успех: Первичный сбой устранён. Городские системы восстановлены без дальнейшего отключения.
- Частичный результат: Распространение сбоя остановлено, но часть систем остаётся недоступной. Службы продолжают восстановление.
- Провал: Источник сбоя не устранён. Отключения распространились на соседние городские системы.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A city infrastructure control hub during a cascading blackout, several failing systems, dark monitors, emergency lighting and overloaded junctions. Keep the key action in the central safe area and leave quiet margins for the game interface.

**Варианты:** успех — задача явно решена и люди в безопасности; частичный — видна спасённая часть и оставшаяся проблема; провал — угроза сохраняется, герои отступили. Не изображать гибель людей, если текст исхода её не утверждает.

### 19. Периметр угрозы
- ID источника: `mission_18`. Файл: `event_threat_perimeter.png`.
- Тип: Патруль. Ключевая характеристика: Харизма. Условия: Сверхлюди.
- Задача: Удерживайте периметр, пока специалисты исследуют источник угрозы.
- Успех: Периметр удержан до конца исследования. Источник угрозы изолирован специалистами.
- Частичный результат: Главные подходы удержаны, но угроза вышла за часть ограждений. Периметр расширяют.
- Провал: Периметр прорван. Специалисты отступили, угроза распространяется по кварталу.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A secured urban perimeter surrounding an unknown superhuman energy source, temporary barriers, scientific instruments and strain on the defensive line. Keep the key action in the central safe area and leave quiet margins for the game interface.

**Варианты:** успех — задача явно решена и люди в безопасности; частичный — видна спасённая часть и оставшаяся проблема; провал — угроза сохраняется, герои отступили. Не изображать гибель людей, если текст исхода её не утверждает.

### 20. Последний сигнал
- ID источника: `mission_19`. Файл: `event_last_signal.png`.
- Тип: Два этапа. Ключевая характеристика: Стойкость. Условия: Песок и земля.
- Задача: Найдите источник сигнала; затем остановите запуск устройства.
- Успех: Устройство обнаружено и отключено до запуска. Сигнал больше не представляет угрозы.
- Частичный результат: Основной запуск сорван, но часть устройства сработала. Зону проверяют специалисты.
- Провал: Остановить запуск не удалось. Район оцеплен, службы ликвидируют последствия.
- Первый этап: Источник сигнала найден. Остаётся сорвать запуск устройства.
- Первый этап, частично: Источник найден слишком поздно. Запуск уже начался, второй этап будет опаснее.
- Дополнительный арт развязки: `event_last_signal_stage2.png`.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A hidden device nearing activation beneath an abandoned urban facility, a final blinking radio beacon, sand and dust covering damaged machinery. Keep the key action in the central safe area and leave quiet margins for the game interface.

**Варианты:** успех — задача явно решена и люди в безопасности; частичный — видна спасённая часть и оставшаяся проблема; провал — угроза сохраняется, герои отступили. Не изображать гибель людей, если текст исхода её не утверждает.

## 8 дилемм во время задания

Иллюстрация показывается в окне выбора. Её не нужно превращать в экран с текстом: варианты действий добавляет игра.

### D1. Гражданские на линии огня
Файл: `dilemma_0.png`.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. Civilians trapped between an armed standoff and an unsafe exit, two possible rescue approaches, protective cover and clear spatial stakes.

### D2. Закрытый шлюз
Файл: `dilemma_1.png`.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A sealed heavy sluice door in an industrial corridor, a damaged manual mechanism and a nearby electronic lock.

### D3. Нестабильный источник
Файл: `dilemma_2.png`.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. An unstable energy core with flickering containment rings, damaged cables and a physical emergency cutoff.

### D4. Ложный сигнал
Файл: `dilemma_3.png`.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A suspicious emergency beacon in an otherwise empty location, conflicting sensor clues and a concealed observation point.

### D5. Переговоры сорваны
Файл: `dilemma_4.png`.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A tense failed negotiation in a public building, a barricade, frightened civilians and an alternative stealth entrance.

### D6. Опасный груз
Файл: `dilemma_5.png`.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A damaged hazardous container in a stopped vehicle, warning symbols represented without readable lettering and improvised containment equipment.

### D7. Заблокированный выход
Файл: `dilemma_6.png`.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A blocked escape corridor with civilians behind debris, a ventilation route and a structural support that might be moved.

### D8. Неизвестный противник
Файл: `dilemma_7.png`.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. An unidentified hostile silhouette revealed through smoke, visible traces of an unusual power, uncertain tactical routes.

## 9 боссов и их арены

Портреты: 8 оригиналов подключены. Для Канцлера Векса ещё нужен отдельный портрет. До открытия боя портрет отображается чёрным силуэтом; повторно скрываться после поражения он не должен.

### B1. Смотритель Ноль
- Район: FINANCIAL; порог: 0 REP.
- Арены: `arena_sentinel_zero_stage1.png`, `arena_sentinel_zero_stage2.png`.
- Событие боя: Дроны наблюдения и захват городских терминалов. Во второй фазе запускает аварийный протокол и прячет настоящий узел среди ложных.
- Успех: оборона первой фазы сломлена / во второй фазе босс побеждён, район освобождён.
- Частичный результат финальной фазы: босс сохраняет район.
- Поражение: −15 REP и одна полная штрафная смена до повторной попытки.

**Prompt, фаза 1:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A municipal surveillance control hub with camera walls, security drones and sealed city terminals. The arena is intact but threatening. No interface and no central hero portrait.

**Prompt, фаза 2:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A municipal surveillance control hub with camera walls, security drones and sealed city terminals. Show the same location after a major escalation: structural damage, exposed mechanisms and the boss power dominating the arena. Preserve the same camera and composition.

### B2. Адмирал Ржавчина
- Район: GREENWICH; порог: 50 REP.
- Арены: `arena_rust_admiral_stage1.png`, `arena_rust_admiral_stage2.png`.
- Событие боя: Магнитные цепи и экзоскелет из судового металла. После разрушения защиты срывает швартовые и заполняет арену скользким паром; бой идёт на сухом пирсе, погружение не требуется.
- Успех: оборона первой фазы сломлена / во второй фазе босс побеждён, район освобождён.
- Частичный результат финальной фазы: босс сохраняет район.
- Поражение: −15 REP и одна полная штрафная смена до повторной попытки.

**Prompt, фаза 1:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A dry dock surrounded by rusted maritime machinery, heavy anchor chains and shipping containers. The arena is intact but threatening. No interface and no central hero portrait.

**Prompt, фаза 2:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A dry dock surrounded by rusted maritime machinery, heavy anchor chains and shipping containers. Show the same location after a major escalation: structural damage, exposed mechanisms and the boss power dominating the arena. Preserve the same camera and composition.

### B3. Неон-Мираж
- Район: CHINATOWN; порог: 100 REP.
- Арены: `arena_neon_mirage_stage1.png`, `arena_neon_mirage_stage2.png`.
- Событие боя: Проекции двойников и ложные цели. Свинцовые перегородки скрывают генераторы от рентген-зрения; во второй фазе гаснут вывески и остаются только отражения.
- Успех: оборона первой фазы сломлена / во второй фазе босс побеждён, район освобождён.
- Частичный результат финальной фазы: босс сохраняет район.
- Поражение: −15 REP и одна полная штрафная смена до повторной попытки.

**Prompt, фаза 1:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A neon-lit street of mirrored facades and fractured glass, cyan and magenta reflections. The arena is intact but threatening. No interface and no central hero portrait.

**Prompt, фаза 2:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A neon-lit street of mirrored facades and fractured glass, cyan and magenta reflections. Show the same location after a major escalation: structural damage, exposed mechanisms and the boss power dominating the arena. Preserve the same camera and composition.

### B4. Горн
- Район: HELLS_KITCHEN; порог: 150 REP.
- Арены: `arena_furnace_stage1.png`, `arena_furnace_stage2.png`.
- Событие боя: Раскалённые захваты и подвижные перегородки литейной. Во второй фазе снимает теплоизоляцию и превращает броню в перегретую печь.
- Успех: оборона первой фазы сломлена / во второй фазе босс побеждён, район освобождён.
- Частичный результат финальной фазы: босс сохраняет район.
- Поражение: −15 REP и одна полная штрафная смена до повторной попытки.

**Prompt, фаза 1:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A giant industrial forge with pressure pipes, furnace gates and glowing molten channels. The arena is intact but threatening. No interface and no central hero portrait.

**Prompt, фаза 2:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A giant industrial forge with pressure pipes, furnace gates and glowing molten channels. Show the same location after a major escalation: structural damage, exposed mechanisms and the boss power dominating the arena. Preserve the same camera and composition.

### B5. Канцлер Векс
- Район: MIDTOWN; порог: 200 REP.
- Арены: `arena_chancellor_vex_stage1.png`, `arena_chancellor_vex_stage2.png`.
- Событие боя: Псионические контракты ломают координацию и переговоры команды. Во второй фазе он объявляет героев нарушителями условий и перенаправляет их приказы.
- Успех: оборона первой фазы сломлена / во второй фазе босс побеждён, район освобождён.
- Частичный результат финальной фазы: босс сохраняет район.
- Поражение: −15 REP и одна полная штрафная смена до повторной попытки.

**Prompt, фаза 1:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. An immaculate corporate boardroom suspended above the city, floating sealed contracts and controlled security barriers. The arena is intact but threatening. No interface and no central hero portrait.

**Prompt, фаза 2:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. An immaculate corporate boardroom suspended above the city, floating sealed contracts and controlled security barriers. Show the same location after a major escalation: structural damage, exposed mechanisms and the boss power dominating the arena. Preserve the same camera and composition.

### B6. Матрона Спор
- Район: PARK; порог: 250 REP.
- Арены: `arena_spore_matron_stage1.png`, `arena_spore_matron_stage2.png`.
- Событие боя: Споровый туман и корни, растущие через бетон. Во второй фазе раскрывает колонию под почвой и атакует земляными потоками; Хронос здесь особенно уязвим.
- Успех: оборона первой фазы сломлена / во второй фазе босс побеждён, район освобождён.
- Частичный результат финальной фазы: босс сохраняет район.
- Поражение: −15 REP и одна полная штрафная смена до повторной попытки.

**Prompt, фаза 1:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A botanical park overtaken by giant roots, fungal canopies and amber spore fog. The arena is intact but threatening. No interface and no central hero portrait.

**Prompt, фаза 2:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A botanical park overtaken by giant roots, fungal canopies and amber spore fog. Show the same location after a major escalation: structural damage, exposed mechanisms and the boss power dominating the arena. Preserve the same camera and composition.

### B7. Барон Обрыв
- Район: WEST_SIDE; порог: 300 REP.
- Арены: `arena_baron_precipice_stage1.png`, `arena_baron_precipice_stage2.png`.
- Событие боя: Меняет направление силы тяжести и отрывает платформы от зданий. Во второй фазе поднимает арену над улицей, требуя от команды точного движения и взаимной страховки.
- Успех: оборона первой фазы сломлена / во второй фазе босс побеждён, район освобождён.
- Частичный результат финальной фазы: босс сохраняет район.
- Поражение: −15 REP и одна полная штрафная смена до повторной попытки.

**Prompt, фаза 1:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A high-altitude skyline arena of floating fragments, broken bridges and gravity-defying platforms. The arena is intact but threatening. No interface and no central hero portrait.

**Prompt, фаза 2:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A high-altitude skyline arena of floating fragments, broken bridges and gravity-defying platforms. Show the same location after a major escalation: structural damage, exposed mechanisms and the boss power dominating the arena. Preserve the same camera and composition.

### B8. Архонт Глушитель
- Район: EAST_SIDE; порог: 350 REP.
- Арены: `arena_archon_silencer_stage1.png`, `arena_archon_silencer_stage2.png`.
- Событие боя: Электромагнитные зоны без питания и атаки без предупреждающих сигналов. Во второй фазе отключает резервную сеть: Кибер-Сова не допускается в операцию без работающего костюма.
- Успех: оборона первой фазы сломлена / во второй фазе босс побеждён, район освобождён.
- Частичный результат финальной фазы: босс сохраняет район.
- Поражение: −15 REP и одна полная штрафная смена до повторной попытки.

**Prompt, фаза 1:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A silver antenna tower during a total blackout, cold white interference rings and silent machinery. The arena is intact but threatening. No interface and no central hero portrait.

**Prompt, фаза 2:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A silver antenna tower during a total blackout, cold white interference rings and silent machinery. Show the same location after a major escalation: structural damage, exposed mechanisms and the boss power dominating the arena. Preserve the same camera and composition.

### B9. Император Нокс
- Район: HARLEM; порог: 400 REP.
- Арены: `arena_emperor_nox_stage1.png`, `arena_emperor_nox_stage2.png`.
- Событие боя: Сингулярность подавляет все характеристики. Во второй фазе рушит границы арены и соединяет давление восьми подчинённых в один удар. Победа требует сильной пятёрки и сохранённых ресурсов.
- Успех: оборона первой фазы сломлена / во второй фазе босс побеждён, район освобождён.
- Частичный результат финальной фазы: босс сохраняет район.
- Поражение: −15 REP и одна полная штрафная смена до повторной попытки.

**Prompt, фаза 1:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. An obsidian coliseum surrounding a dark singularity, a fractured floating crown motif and rare gold cracks. The arena is intact but threatening. No interface and no central hero portrait.

**Prompt, фаза 2:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. An obsidian coliseum surrounding a dark singularity, a fractured floating crown motif and rare gold cracks. Show the same location after a major escalation: structural damage, exposed mechanisms and the boss power dominating the arena. Preserve the same camera and composition.

## Системные события

### Перехват по пути
Рекомендуемый арт: `system_villain_interception.png`.
Злодей связывает героя отдельной схваткой на карте. Герой занят 45 секунд, исходный вызов доступен для другого отряда.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A lone anonymous superhero intercepted halfway through a route by a threatening villain, a blocked city street and clear sense of a sudden ambush.

### Отказ от выезда
Рекомендуемый арт: `system_hero_refusal.png`.
Уставший герой отказывается и уходит отдыхать; остальной отряд не отправлен.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. An exhausted anonymous superhero at a dispatch station, resting equipment and a respectful pause before a new assignment.

### Срыв Титана Рекса
Рекомендуемый арт: `system_titan_loss_of_control.png`.
Вне учебного района у Титана есть риск задеть напарника. Текст должен отличать стресс, травму и эвакуацию.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A massive green armored reptilian hero struggling to regain control, a teammate keeping a safe distance, scattered debris, no graphic injury.

### Травма и эвакуация
Рекомендуемый арт: `system_hero_injury.png`.
Травмированный герой недоступен, его можно лечить аптечкой. В учебном районе обычные миссии травм не дают.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. An anonymous masked superhero receiving first aid beside a rescue vehicle, a clean medical kit and reassuring emergency lighting.

### Аптечка и восстановление
Рекомендуемый арт: `system_hero_recovery.png`.
Одна аптечка снимает одну травму; базовая цена $75, в штабе V — $50.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A compact futuristic first aid kit opened on a dark teal workbench, bright medical supplies and a calm cyan task light.

### Не успели отправить отряд
Рекомендуемый арт: `system_mission_timeout.png`.
Истёк срок ответа. Вызов пропущен и исчезает с карты.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. An empty emergency staging point after responders missed their response window, distant emergency vehicles taking over, abandoned signal beacon.

### Контракт провален
Рекомендуемый арт: `system_contract_failed.png`.
Провал по безопасности, долгу или невыполненному контракту; продолжить нельзя, доступна новая игра.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A shuttered superhero dispatch office at night, dark tactical screens and a closed operations desk, sober atmosphere without readable text.

### Контракт выполнен
Рекомендуемый арт: `system_contract_completed.png`.
Итог кампании с выполненной целью; разблокируется бесконечная смена.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. A restored city skyline at dawn viewed from a superhero dispatch headquarters, orderly lights and hopeful atmosphere without celebratory text.

## 13 событий применения способностей

Это дополнительные иллюстрации, а не обязательные задания. Сами портреты уже есть. Здесь уместен крупный акцент на действии и силе.

### Вольт-Раннер — Импульсный Разряд
Рекомендуемый арт: `power_volt_runner.png`.
Мгновенно доставляет летящий отряд на точку.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. Ability activation vignette for Вольт-Раннер: Импульсный Разряд. Visualize this action: Мгновенно доставляет летящий отряд на точку. Match the supplied character portrait design exactly; focus on the ability rather than a static portrait.

### Гранит — Каменный Бастион
Рекомендуемый арт: `power_granite.png`.
Отряд не получает травм и не теряет безопасность при провале текущей миссии.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. Ability activation vignette for Гранит: Каменный Бастион. Visualize this action: Отряд не получает травм и не теряет безопасность при провале текущей миссии. Match the supplied character portrait design exactly; focus on the ability rather than a static portrait.

### Шепот — План в тени
Рекомендуемый арт: `power_whisper.png`.
Мгновенно выигрывает текущую дилемму независимо от проверки.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. Ability activation vignette for Шепот: План в тени. Visualize this action: Мгновенно выигрывает текущую дилемму независимо от проверки. Match the supplied character portrait design exactly; focus on the ability rather than a static portrait.

### Пылающий Кулак — Сверхновая
Рекомендуемый арт: `power_blaze_fist.png`.
Выполнение вдвое быстрее; +3 Сила отряду на текущей миссии.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. Ability activation vignette for Пылающий Кулак: Сверхновая. Visualize this action: Выполнение вдвое быстрее; +3 Сила отряду на текущей миссии. Match the supplied character portrait design exactly; focus on the ability rather than a static portrait.

### Кибер-Сова — Перехват Протокола
Рекомендуемый арт: `power_cyber_owl.png`.
Замораживает ожидание всех текущих вызовов на 15 секунд.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. Ability activation vignette for Кибер-Сова: Перехват Протокола. Visualize this action: Замораживает ожидание всех текущих вызовов на 15 секунд. Match the supplied character portrait design exactly; focus on the ability rather than a static portrait.

### Паладин Люкс — Свет Эгиды
Рекомендуемый арт: `power_paladin_lux.png`.
Снимает усталость и стресс со всего отряда.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. Ability activation vignette for Паладин Люкс: Свет Эгиды. Visualize this action: Снимает усталость и стресс со всего отряда. Match the supplied character portrait design exactly; focus on the ability rather than a static portrait.

### Крио-Валькирия — Память мышц
Рекомендуемый арт: `power_cryo_valkyrie.png`.
Древняя боевая выучка обнуляет требование Стойкости на текущей миссии.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. Ability activation vignette for Крио-Валькирия: Память мышц. Visualize this action: Древняя боевая выучка обнуляет требование Стойкости на текущей миссии. Match the supplied character portrait design exactly; focus on the ability rather than a static portrait.

### Фантом Зеро — Точный заход
Рекомендуемый арт: `power_wraith_zero.png`.
В одиночку получает +3 к командному броску: точная стрельба и работа катаной.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. Ability activation vignette for Фантом Зеро: Точный заход. Visualize this action: В одиночку получает +3 к командному броску: точная стрельба и работа катаной. Match the supplied character portrait design exactly; focus on the ability rather than a static portrait.

### Титан Рекс — Гравитационный Удар
Рекомендуемый арт: `power_titan_rex.png`.
Компенсирует недостающие статы своей эффективной Силой.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. Ability activation vignette for Титан Рекс: Гравитационный Удар. Visualize this action: Компенсирует недостающие статы своей эффективной Силой. Match the supplied character portrait design exactly; focus on the ability rather than a static portrait.

### Сирена Нова — Рентген-разведка
Рекомендуемый арт: `power_siren_nova.png`.
Видит скрытую угрозу: +3 Интеллекта отряду на текущей миссии. Свинец блокирует способность.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. Ability activation vignette for Сирена Нова: Рентген-разведка. Visualize this action: Видит скрытую угрозу: +3 Интеллекта отряду на текущей миссии. Свинец блокирует способность. Match the supplied character portrait design exactly; focus on the ability rather than a static portrait.

### Эгида Прайм — Небесный Авангард
Рекомендуемый арт: `power_aegis_prime.png`.
+4 к командному броску и преимущество на текущей миссии. Помеха может погасить преимущество.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. Ability activation vignette for Эгида Прайм: Небесный Авангард. Visualize this action: +4 к командному броску и преимущество на текущей миссии. Помеха может погасить преимущество. Match the supplied character portrait design exactly; focus on the ability rather than a static portrait.

### Хронос-Прайм — Остановка времени
Рекомендуемый арт: `power_chronos_rex.png`.
Раз в смену мгновенно завершает работу отряда на месте; при выполненных требованиях гарантирован успех, иначе скрытая проверка.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. Ability activation vignette for Хронос-Прайм: Остановка времени. Visualize this action: Раз в смену мгновенно завершает работу отряда на месте; при выполненных требованиях гарантирован успех, иначе скрытая проверка. Match the supplied character portrait design exactly; focus on the ability rather than a static portrait.

### Арахнид-Стелс — Вертикальный маршрут
Рекомендуемый арт: `power_arachnid_stealth.png`.
Хождение по стенам обнуляет требование Ловкости на текущей операции.

**Prompt:** Landscape game event illustration, 16:9 composition, low-poly geometric vector art with faceted shapes and clean flat shading, premium superhero dispatch RPG, dark teal and navy palette with controlled cyan and amber lighting, clear visual storytelling, no named superhero, no UI, no text, no labels, no border. Ability activation vignette for Арахнид-Стелс: Вертикальный маршрут. Visualize this action: Хождение по стенам обнуляет требование Ловкости на текущей операции. Match the supplied character portrait design exactly; focus on the ability rather than a static portrait.

## Что подключается автоматически

- `event_<key>.png` — базовый арт задания; варианты исходов и вторых этапов выбираются по суффиксам.
- `dilemma_0.png` … `dilemma_7.png` — иллюстрации дилемм.
- `arena_<boss>_stage1.png` / `_stage2.png` — арены боссов.
- `hq_level_1.png` … `hq_level_5.png` — пять уровней штаба.
- Системные события и иллюстрации способностей перечислены как дополнительный комплект; их можно подключать по мере появления файлов.
