using System.Collections.Generic;

namespace CapeOps.Core
{
    public sealed class HeroDefinition
    {
        public readonly string id;
        public readonly string name;
        public readonly string art;
        public readonly float[] stats;
        public HeroDefinition(string id, string name, params float[] stats)
        {
            this.id = id; this.name = name; this.stats = stats; art = "Art/hero_" + id;
        }
    }

    public sealed class DistrictDefinition
    {
        public readonly string id;
        public readonly string name;
        public readonly string art;
        public readonly string boss;
        public DistrictDefinition(string id, string name, string art, string boss)
        {
            this.id = id; this.name = name; this.art = "Art/" + art; this.boss = boss;
        }
    }

    public sealed class MissionDefinition
    {
        public readonly string id;
        public readonly string title;
        public readonly string description;
        public readonly int reward;
        public readonly int reputation;
        public readonly int minHeroes;
        public readonly float[] requirements;
        public readonly string art;
        public MissionDefinition(string id, string title, string description, int reward, int reputation, int minHeroes, string art, params float[] requirements)
        {
            this.requirements = requirements;
            this.id = id; this.title = title; this.description = description;
            this.reward = reward; this.reputation = reputation; this.minHeroes = minHeroes;
            this.art = "Art/" + art;
        }
    }

    public static class CapeOpsData
    {
        public static readonly HeroDefinition[] Heroes =
        {
            new HeroDefinition("volt_runner", "Вольт-Раннер", 1.0f, 3.0f, 1.0f, 2.0f, 1.0f),
            new HeroDefinition("granite", "Гранит", 3.0f, 1.0f, 3.0f, 1.0f, 3.0f),
            new HeroDefinition("whisper", "Шепот", 1.0f, 3.0f, 3.0f, 2.0f, 1.0f),
            new HeroDefinition("blaze_fist", "Пылающий Кулак", 3.0f, 5.0f, 2.0f, 3.0f, 4.0f),
            new HeroDefinition("cyber_owl", "Кибер-Сова", 3.0f, 5.0f, 7.5f, 4.0f, 4.0f),
            new HeroDefinition("paladin_lux", "Паладин Люкс", 8.5f, 7.0f, 6.5f, 8.5f, 8.5f),
            new HeroDefinition("cryo_valkyrie", "Крио-Валькирия", 8.5f, 7.0f, 2.5f, 4.0f, 8.0f),
            new HeroDefinition("wraith_zero", "Фантом Зеро", 6.5f, 8.5f, 7.0f, 3.0f, 5.0f),
            new HeroDefinition("titan_rex", "Титан Рекс", 8.5f, 4.0f, 3.5f, 4.5f, 8.5f),
            new HeroDefinition("siren_nova", "Сирена Нова", 4.0f, 6.5f, 7.5f, 8.5f, 5.5f),
            new HeroDefinition("aegis_prime", "Эгида Прайм", 8.5f, 7.5f, 7.0f, 9.0f, 8.5f),
            new HeroDefinition("chronos_rex", "Хронос-Прайм", 6.0f, 9.0f, 9.5f, 7.5f, 7.0f),
            new HeroDefinition("arachnid_stealth", "Арахнид-Стелс", 7.0f, 8.5f, 7.0f, 6.0f, 3.0f)
        };

        public static readonly DistrictDefinition[] Districts =
        {
            new DistrictDefinition("zero_quarter", "Нулевой квартал", "district_01_zero_quarter", "Смотритель Ноль"),
            new DistrictDefinition("docks", "Доки", "district_02_docks", "Адмирал Ржавчина"),
            new DistrictDefinition("neon_strip", "Неон-Стрип", "district_03_neon_strip", "Неон-Мираж"),
            new DistrictDefinition("furnace", "Котёл", "district_04_furnace", "Горн"),
            new DistrictDefinition("civic_center", "Сивик-центр", "district_05_civic_center", "Канцлер Векс"),
            new DistrictDefinition("spore_gardens", "Споровые сады", "district_06_spore_gardens", "Матрона Спор"),
            new DistrictDefinition("west_heights", "Вест-Хайтс", "district_07_west_heights", "Барон Обрыв"),
            new DistrictDefinition("fractured_spire", "Расколотый шпиль", "district_08_fractured_spire", "Архонт Глушитель"),
            new DistrictDefinition("nox_citadel", "Цитадель Нокса", "district_09_nox_citadel", "Император Нокс")
        };

        public static readonly MissionDefinition[] Missions =
        {
            new MissionDefinition("warehouse_patrol", "Патруль складов", "Проверьте склады и найдите источник тревоги.", 80, 6, 1, "event_warehouse_patrol", 1f, 2f, 1f, 1f, 1f),
            new MissionDefinition("short_circuit", "Короткое замыкание", "Отключите повреждённую сеть до повторного разряда.", 90, 7, 2, "event_short_circuit", 1f, 3f, 2f, 1f, 2f),
            new MissionDefinition("missing_contact", "Поиск пропавшего", "Соберите свидетельства и найдите человека.", 100, 8, 2, "event_missing_contact", 1f, 2f, 2f, 2f, 1f),
            new MissionDefinition("black_transmitter", "Взлом передатчика", "Проникните в сеть и отключите чёрный передатчик.", 110, 8, 2, "event_black_transmitter", 1f, 2f, 3f, 1f, 1f),
            new MissionDefinition("rescue_cat", "Кошка на крыше", "Помогите жителям и верните питомца владельцу.", 30, 2, 1, "event_night_surveillance", 1f, 2f, 0f, 0f, 0f),
            new MissionDefinition("buy_food", "Срочная доставка", "Купите продукты для запертого дома и доставьте их вовремя.", 25, 2, 1, "event_witness_guard", 1f, 1f, 0f, 1f, 1f),
            new MissionDefinition("crossing", "Опасный перекрёсток", "Помогите пожилой женщине безопасно перейти перекрытую улицу.", 25, 2, 1, "event_transit_accident", 0f, 1f, 0f, 2f, 0f),
            new MissionDefinition("boss_clue", "След босса", "Изучите маршрут банды и добудьте фрагмент досье.", 70, 5, 2, "event_night_surveillance", 1f, 2f, 2f, 1f, 1f)
        };

        public static bool HasHero(string id) => System.Array.Exists(Heroes, h => h.id == id);
        public static bool HasMission(string id) => System.Array.Exists(Missions, m => m.id == id);

        public static HeroDefinition Hero(string id)
        {
            foreach (var hero in Heroes) if (hero.id == id) return hero;
            return Heroes[0];
        }

        public static MissionDefinition Mission(string id)
        {
            foreach (var mission in Missions) if (mission.id == id) return mission;
            return Missions[0];
        }
    }
}
