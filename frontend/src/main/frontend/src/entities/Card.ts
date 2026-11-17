import { Counter } from './Counter';
import { CounterType } from './CounterType';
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
    public inExilePlayable: boolean = false; // true if the card is in exile and playable , like after an adventure was cast or certain red cards that exile top of library to play
    public powerIncreaseFromText: number = 0; // some cards have text that increases equipped creatures power and toughness, like equipment or auras, this is the amount of increase from that text
    public toughnessIncreaseFromText: number = 0; // some cards have text that increases equipped creatures power and toughness, like equipment or auras, this is the amount of increase from that text
    public rawStats: boolean  = true // if true, show regular power toughness, if false, show power and toughness with equipment and counters applied

    constructor(name: string, text: string, manaCost: string, types: string[], power: number = 0, toughness: number = 0) {
        this.name = name;
        this.text = text;
        this.manaCost = manaCost;
        this.power = power;
        this.toughness = toughness;
        this.types = types;

        this.parsePTIncreasesFromText();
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

    getModifiedPower(): number {
        const counterModifier = this.counters.reduce((total, counter) => {
            if (counter.getType() === CounterType.PLUS_ONE_PLUS_ONE) {
                return total + counter.getAmount();
            }
            if (counter.getType() === CounterType.MINUS_ONE_MINUS_ONE) {
                return total - counter.getAmount();
            }
            return total;
        }, 0);
        const attachmentModifier = this.attached.reduce(
            (total, attachedCard) => total + attachedCard.getPowerIncreaseFromText(),
            0
        );
        return this.power + counterModifier + attachmentModifier;
    }

    getModifiedToughness(): number {
        const counterModifier = this.counters.reduce((total, counter) => {
            if (counter.getType() === CounterType.PLUS_ONE_PLUS_ONE) {
                return total + counter.getAmount();
            }
            if (counter.getType() === CounterType.MINUS_ONE_MINUS_ONE) {
                return total - counter.getAmount();
            }
            return total;
        }, 0);
        const attachmentModifier = this.attached.reduce(
            (total, attachedCard) => total + attachedCard.getToughnessIncreaseFromText(),
            0
        );
        return this.toughness + counterModifier + attachmentModifier;
    }

    getPowerIncreaseFromText(): number {
        return this.powerIncreaseFromText;
    }

    getToughnessIncreaseFromText(): number {
        return this.toughnessIncreaseFromText;
    }

    addCounter(counter: Counter): void {
        if(!this.counters) {
            this.counters = [];
        }
        const existingCounter = this.counters.find(c =>
            c.getType() === counter.getType() && c.getName() === counter.getName()
        );
        if(existingCounter) {
            existingCounter.setAmount(existingCounter.getAmount() + counter.getAmount());
        } else {
            this.counters.push(counter);
        }
    }

    reduceCounterAmount(counterType: CounterType, amount: number): void {
        const counter = this.counters.find(c => c.getType() === counterType);
        if (counter) {
            const newAmount = counter.getAmount() - amount;
            if (newAmount <= 0) {
                this.counters = this.counters.filter(c => c !== counter);
            } else {
                counter.setAmount(newAmount);
            }
        }
    }

    /**
     * parses Power and toughness increases  (! and decreaes -+3/-3 cards exist!) from the card text and sets the powerIncreaseFromText and toughnessIncreaseFromText properties accordingly
     * setting it in fields saves on cpu cycles when calculating power and toughness
     */
    private parsePTIncreasesFromText(): void {
        const powerIncreaseMatch = this.text.match(/(?:Equipped|Enchanted) creature gets \+(\d+)\/\+(\d+)/);
        if (powerIncreaseMatch) {
            this.powerIncreaseFromText = parseInt(powerIncreaseMatch[1], 10);
            this.toughnessIncreaseFromText = parseInt(powerIncreaseMatch[2], 10);
        }
    }
}