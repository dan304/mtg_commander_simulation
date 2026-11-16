export class Card {

    private name: string;
    private text : string;
    private manaCost: string;
    private power: number;
    private toughness: number;
    private types : string[];


    constructor(name: string, text: string, manaCost: string, types: string[], power: number = 0, toughness: number = 0) {
        this.name = name;
        this.text = text;
        this.manaCost = manaCost;
        this.power = power;
        this.toughness = toughness;
        this.types = types;
    }

    getName(): string {
        return this.name;
    }

    getText(): string {
        return this.text;
    }

    getManaCost(): string {
        return this.manaCost;
    }

    getTypes(): string[] {
        return this.types;
    }

    getPower(): number {
        return this.power;
    }

    getToughness(): number {
        return this.toughness;
    }
 }