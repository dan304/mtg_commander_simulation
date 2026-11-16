import { CounterType } from './CounterType';
export class Counter {
    private type: CounterType;
    private amount: number;
    private name: string;

    constructor(type: CounterType, amount: number, name: string) { 
        this.type = type;
        this.amount = amount;
        this.name = name;
    }

    getType(): CounterType {
        return this.type;
    }

    getAmount(): number {
        return this.amount;
    }

    getName(): string {
        return this.name;
    }

    setCounterType(type: CounterType): void {
        this.type = type;
    }

    setAmount(amount: number): void {
        this.amount = amount;
    }

    setName(name: string): void {
        this.name = name;
    }
}