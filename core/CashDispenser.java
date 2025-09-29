package core;

import java.util.*;

public class CashDispenser {
    // denomination -> count
    private final NavigableMap<Integer, Integer> notes = new TreeMap<>(Comparator.reverseOrder());

    public CashDispenser(Map<Integer,Integer> initial){
        notes.putAll(initial);
    }

    public Map<Integer,Integer> getInventory(){ return Collections.unmodifiableMap(notes); }

    public int totalCash(){
        int sum = 0;
        for(var e: notes.entrySet()) sum += e.getKey() * e.getValue();
        return sum;
    }

    // Attempt to dispense amount using available notes (greedy with backtracking lite)
    public Map<Integer,Integer> dispense(int amount) {
        if(amount <= 0) throw new IllegalArgumentException("Amount must be > 0");
        if(amount > totalCash()) return null;

        // simple bounded DFS over denominations for feasibility
        List<Integer> denoms = new ArrayList<>(notes.keySet());
        Map<Integer,Integer> best = tryDispense(amount, 0, denoms, new HashMap<>());
        if(best != null){
            // deduct
            for(var e: best.entrySet()){
                int denom = e.getKey(), cnt = e.getValue();
                notes.put(denom, notes.get(denom) - cnt);
            }
        }
        return best;
    }

    private Map<Integer,Integer> tryDispense(int remaining, int idx, List<Integer> denoms, Map<Integer,Integer> use){
        if(remaining == 0) return new HashMap<>(use);
        if(idx >= denoms.size()) return null;

        int d = denoms.get(idx);
        int maxCanUse = Math.min(remaining / d, notes.get(d));
        for(int k = maxCanUse; k >= 0; k--){
            use.put(d, k);
            Map<Integer,Integer> res = tryDispense(remaining - k * d, idx + 1, denoms, use);
            if(res != null) return res;
        }
        use.remove(d);
        return null;
    }

    public void load(int denom, int count){
        notes.put(denom, notes.getOrDefault(denom,0)+count);
    }
}
