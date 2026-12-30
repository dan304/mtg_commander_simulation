import { Counter } from './Counter';
import { CounterType } from './CounterType';
import { CardType } from './CardType';
import { ManaCost } from './ManaCost';
export interface CardFace {
  name: string;
  text: string | null;
  manaCost: string | null;
  typeLine: string | null;
  power: string | null;
  toughness: string | null;
  imagePath: string | null;
}

export class Card {

  public id: number | null = null;
  public gameInstanceId: number | null = null;
  public alternativeTitle: string | null = null;
  public permanent: boolean;
  public manaAsString: string;
  public mana: ManaCost;
  public type: CardType[];
  public colour: string[] = [];
  public sfyllId: string | null = null;
  public normalImageUri: string | null = null;
  public imagePath: string | null = null;
  // null for single-faced cards; otherwise whether the front or back face is shown and active.
  public frontFace: boolean | null = null;
  public faces: CardFace[] | null = null; // [front, back]
  public inExile: boolean = false;
  public inGraveyard: boolean = false;
  public faceDown: boolean = false;
  public foretold: boolean = false;
  public canBePlayedFromExile: boolean = false;
  public canBePlayedFromGraveyard: boolean = false;

  private name: string;
  private text : string;
  private power: number;
  private toughness: number;
  public tapped: boolean = false;
  public summoningSick: boolean = false;
  public counters : Counter[] = new Array<Counter>();
  public attached: Card[] = [];
  public legendary: boolean = false;
  public planeswalkerLoyalty: number = 0;
  public isToken: boolean = false;
  public temporaryToken: boolean = false;
  public stackCount: number = 1;
  public stackInstanceIds: number[] = [];
  public isCommander: boolean = false;
  public commanderManaTax: number = 0; // increases by two everytime it is cast from the command zone
  public inCommanderZone: boolean = false; // true if the card is in the command zone
  public inExilePlayable: boolean = false; // true if the card is in exile and playable , like after an adventure was cast or certain red cards that exile top of library to play
  public powerIncreaseFromText: number = 0; // some cards have text that increases equipped creatures power and toughness, like equipment or auras, this is the amount of increase from that text
  public toughnessIncreaseFromText: number = 0; // some cards have text that increases equipped creatures power and toughness, like equipment or auras, this is the amount of increase from that text
  public rawStats: boolean  = true; // if true, show regular power toughness, if false, show power and toughness with equipment and counters applied

  constructor(
    name: string,
    text: string,
    manaCost: string | ManaCost,
    types: Array<string | CardType>,
    power: number = 0,
    toughness: number = 0
  ) {
    this.name = name;
    this.text = text;
    this.mana = typeof manaCost === 'string' ? ManaCost.parse(manaCost) : manaCost;
    this.manaAsString = typeof manaCost === 'string' ? manaCost : manaCost.toString();
    this.power = power;
    this.toughness = toughness;
    this.type = types.map(type => CardType.from(type));
    this.permanent = this.type.some(type =>
      type.is(CardType.CREATURE) ||
            type.is(CardType.ARTIFACT) ||
            type.is(CardType.ENCHANTMENT) ||
            type.is(CardType.LAND) ||
            type.is(CardType.PLANESWALKER)
    );

    this.parsePTIncreasesFromText();
  }

  getName(): string {
    return this.name;
  }

  getText(): string {
    return this.text;
  }

  // Swaps title, rules text, type, stats and art to the requested side of a double-faced card.
  showFace(front: boolean): void {
    const face = this.faces?.[front ? 0 : 1];
    if (!face) {
      return;
    }
    this.frontFace = front;
    this.name = face.name;
    this.text = face.text ?? '';
    this.setManaAsString(face.manaCost ?? '');
    this.setType((face.typeLine ?? '').split(/[\s—–-]+/).filter(type => type));
    this.power = Number(face.power) || 0;
    this.toughness = Number(face.toughness) || 0;
    this.imagePath = face.imagePath;
    this.powerIncreaseFromText = 0;
    this.toughnessIncreaseFromText = 0;
    this.parsePTIncreasesFromText();
  }

  // Creatures without Haste become summoning sick when they enter the battlefield.
  applySummoningSickness(): void {
    const isCreature = this.type.some(type => type.is(CardType.CREATURE));
    this.summoningSick = isCreature && !/\bhaste\b/i.test(this.text ?? '');
  }

  getManaCost(): string {
    return this.manaAsString || this.mana.toString();
  }

  getMana(): ManaCost {
    return this.mana;
  }

  setMana(mana: ManaCost): void {
    this.mana = mana;
    this.manaAsString = mana.toString();
  }

  setManaAsString(manaAsString: string): void {
    this.manaAsString = manaAsString;
    this.mana = ManaCost.parse(manaAsString);
  }

  getType(): CardType[] {
    return this.type;
  }

  setType(types: Array<string | CardType>): void {
    this.type = types.map(type => CardType.from(type));
    this.permanent = this.type.some(type =>
      type.is(CardType.CREATURE) ||
            type.is(CardType.ARTIFACT) ||
            type.is(CardType.ENCHANTMENT) ||
            type.is(CardType.LAND) ||
            type.is(CardType.PLANESWALKER)
    );
  }

  getTypes(): string[] {
    return this.type.map(type => type.name);
  }

  getAttachedEquipmentOrAuras(): Card[] {
    return this.attached;
  }

  setAttachedEquipmentOrAuras(cards: Card[]): void {
    this.attached = cards;
  }

  get attachedEquipmentOrAuras(): Card[] {
    return this.attached;
  }

  set attachedEquipmentOrAuras(cards: Card[]) {
    this.attached = cards;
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
