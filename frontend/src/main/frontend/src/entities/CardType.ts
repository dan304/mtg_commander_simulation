export class CardType {
    static readonly CREATURE = new CardType('CREATURE');
    static readonly INSTANT = new CardType('INSTANT');
    static readonly SORCERY = new CardType('SORCERY');
    static readonly ENCHANTMENT = new CardType('ENCHANTMENT');
    static readonly ARTIFACT = new CardType('ARTIFACT');
    static readonly LAND = new CardType('LAND');
    static readonly PLANESWALKER = new CardType('PLANESWALKER');
    static readonly LEGENDARY = new CardType('LEGENDARY');
    static readonly WORLD = new CardType('WORLD');
    static readonly ONGOING = new CardType('ONGOING');
    static readonly SNAPSHOT = new CardType('SNAPSHOT');

    private static readonly knownTypes = [
        CardType.CREATURE,
        CardType.INSTANT,
        CardType.SORCERY,
        CardType.ENCHANTMENT,
        CardType.ARTIFACT,
        CardType.LAND,
        CardType.PLANESWALKER,
        CardType.LEGENDARY,
        CardType.WORLD,
        CardType.ONGOING,
        CardType.SNAPSHOT
    ];

    constructor(public readonly name: string) { }

    static from(value: string | CardType): CardType {
        if (value instanceof CardType) {
            return value;
        }

        const name = value.trim();
        const knownType = CardType.knownTypes.find(
            type => type.name.toLocaleLowerCase() === name.toLocaleLowerCase()
        );
        return knownType ?? new CardType(name);
    }

    is(value: string | CardType): boolean {
        return this.name.toLocaleLowerCase() === CardType.from(value).name.toLocaleLowerCase();
    }

    toString(): string {
        return this.name;
    }
}
