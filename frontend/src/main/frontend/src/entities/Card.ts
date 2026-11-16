import { Counter } from './Counter';
export class Card {

    private name: string;
    private text : string;
    private manaCost: string;
    private power: number;
    private toughness: number;
    private types : string[];
    public tapped: boolean = false;
    public counters : Counter[] = new Array<Counter>();
    public attached: Card[] = [];
    public legendary: boolean = false;
    public planeswalkerLoyalty: number = 0;
    public isToken: boolean = false;
    public isCommander: boolean = false;
    public commanderManaTax: number = 0; // increases by two everytime it is cast from the command zone
    public inCommanderZone: boolean = false; // true if the card is in the command zone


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

    addCounter(counter: Counter): void {
        if(!this.counters) {
            this.counters = [];
        }
        if(this.counters.map(c => c.getName()).includes(counter.getName())) {
            const existingCounter = this.counters.find(c => c.getName() === counter.getName());
            if(existingCounter) {
                existingCounter.setAmount(existingCounter.getAmount() + counter.getAmount());
            }
        } else {
            this.counters.push(counter);
        }
    }
 }