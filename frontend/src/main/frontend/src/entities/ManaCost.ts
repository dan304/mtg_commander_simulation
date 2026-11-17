export class ManaCost {
    constructor(
        public colorless: number = 0,
        public coloredMana: Record<string, number> = {},
        public alternativeCosts: string[] = [],
        public phyrexian: boolean = false,
        public canPayWithLife: boolean = false
    ) { }

    static parse(value: string | null | undefined): ManaCost {
        const manaCost = new ManaCost();
        if (!value) {
            return manaCost;
        }

        const symbols = value.matchAll(/\{([^}]+)\}/g);
        for (const symbolMatch of symbols) {
            const symbol = symbolMatch[1].trim();
            if (/^\d+$/.test(symbol)) {
                manaCost.colorless += Number(symbol);
                continue;
            }

            manaCost.coloredMana[symbol] = (manaCost.coloredMana[symbol] ?? 0) + 1;
            if (symbol.toLocaleUpperCase().endsWith('/P')) {
                manaCost.phyrexian = true;
                manaCost.canPayWithLife = true;
            }
        }

        return manaCost;
    }

    toString(): string {
        const symbols: string[] = [];
        if (this.colorless > 0) {
            symbols.push(`{${this.colorless}}`);
        }

        for (const [symbol, count] of Object.entries(this.coloredMana)) {
            for (let index = 0; index < count; index++) {
                symbols.push(`{${symbol}}`);
            }
        }

        return symbols.join('');
    }
}
