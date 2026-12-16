package com.mtg.commander.model;

import java.util.*;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicBoolean;

public class ManaCost {
    private Map<String, Integer> colouredMana;
    private Set<String> alternativeCosts;
    private boolean phyrexian;
    private boolean canPayWithLife;
    
    public ManaCost() {
        this.colouredMana = new HashMap<>();
        this.alternativeCosts = new HashSet<>();
    }
    

    public void addColourToMap(String colour, int amount) {
        if(colouredMana.containsKey(colour)){
            colouredMana.put(colour, colouredMana.get(colour) + amount);
        }else {
            colouredMana.put(colour, amount);
        }
    }

    public void addColourToMap(Entry<String, Integer> manaToAdd) {
        this.addColourToMap(manaToAdd.getKey(), manaToAdd.getValue());
    }

    // Getters and setters
    public Map<String, Integer> getColouredMana() {
        return colouredMana;
    }
    
    public void setColouredMana(Map<String, Integer> coloredMana) {
        this.colouredMana = coloredMana;
    }
    
    public Set<String> getAlternativeCosts() {
        return alternativeCosts;
    }
    
    public void setAlternativeCosts(Set<String> alternativeCosts) {
        this.alternativeCosts = alternativeCosts;
    }
    
    public boolean isPhyrexian() {
        return phyrexian;
    }
    
    public void setPhyrexian(boolean phyrexian) {
        this.phyrexian = phyrexian;
    }
    
    public boolean canPayWithLife() {
        return canPayWithLife;
    }
    
    public void setCanPayWithLife(boolean canPayWithLife) {
        this.canPayWithLife = canPayWithLife;
    }
    
    /**
     * Calculates the cost in life and remaining mana if all phyrexian mana 
     * is paid with 2 life each
     * @return ManaCost with reduced values
     */
    public ManaCost calculateLifeAndRemainingManaCost() {
        int lifeCost = 0;
        Map<String, Integer> remainingMana = new HashMap<>();
        
        // Copy existing colored mana
        for (Map.Entry<String, Integer> entry : this.colouredMana.entrySet()) {
            String key = entry.getKey();
            int count = entry.getValue();
            
            if (key.endsWith("/P")) {
                // Phyrexian mana - 2 life per unit
                lifeCost += count * 2;

            } else {
                // Regular mana - no life cost, just add to remaining
                remainingMana.put(key, count);
            }
        }

        // add lifepoint cost as value to pay
        remainingMana.put("lp", lifeCost);

        
        ManaCost newCost = new ManaCost();
        newCost.setColouredMana(remainingMana);
        return newCost;
    }

    /**
     * test to see if this ManaPool can cover the cost of a card
     *  TODO: replace this one, it is way too complicated to track all kinds of mana combinations in a single manacost object than initially assumed
     *   there are better, easier to compute ways
     * @param otherManaCost
     * @return
     */
    public boolean coversManaCost(ManaCost otherManaCost) {
        AtomicBoolean fits = new AtomicBoolean(true);
        otherManaCost.getColouredMana().forEach((col, am) -> {
            if(this.colouredMana.get(col) < am){
                fits.set(false);
            }
        });

        return fits.get();
    }

    public boolean canBePaidByManaPool(List<GameCardInstance> availableLands, List<GameCardInstance> manaDorks, int lifepoints) {

        // the cost get subtracts with each step in here by the amount of mana that these lands and mana dorks can produce
        Map<String, Integer> costToPay = new HashMap(this.getColouredMana());

        // Order of checking if it can be paid:
        // 1. pay colourless cost with as much Colourless Mana as possible, if available , (either with artifacts like sol rings or certain lands, card text like "{T}: Add {C}" , or {T}: Add {C}{C} (which adds 2 mana)
        int remainingColourless = 0;

        // 2. pay the coloured mana costs if possible with basic lands
        List<GameCardInstance> basicLandsMana
        // 3. pay the remaining coloured mana with dual / multicoloured lands, or cards that offer "any colour"

        // 4 if there is any colourless cost from step 1 left in variable remainingColourless, pay with the remaining cards.

        // 5. if the mana has costs of lifepoints, "lp" as key in the map,  check if  lifepoints- costToPay.getKey("lp")  > 0  , else return false

        // return false if there is still mana cost amounts left
        // return true if the costToPay Map has only 0 values in each entry left

        return false;
    }

    private ManaCost parseForColouredManaValues(List<GameCardInstance> availableLands,
                                                List<GameCardInstance> manaDorks) {
        // TODO : implement actual parsing of basic text to find out which kind mana it taps for
        //  how do we handle cards like command tower, that tap for any color? its own mana - map entry , "ac" , for any colour?
        //  how do we handle dual lands (taps for either or) , and tri lands (taps for 1 of 3 given colours) , and how do we handle lands that return 2 different coloured manas in exchange for 1 colourless?


        throw new UnsupportedOperationException("Unimplemented method 'parseForColouredManaValues'");
    }
}
