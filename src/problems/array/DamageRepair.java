package problems.array;

import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.Queue;

// 1,2,3,4,5
// 1,2,1,2,1
// machine range=1, machine time=1
//run1 {0,1,0,2,1}, run2 = {0,0,0,1,1}, run3 = {0,0,0,0,0}
public class DamageRepair {
    //This class will represent position and how many machine run required to fix the damage
    class Damage {
        int pos;
        int need;

        Damage(int pos, int need) {
            this.pos = pos;
            this.need = need;
        }
    }

    // This class will represent existing last index and active run till this index
    class Event {
        int expirePos;
        int count;

        Event(int expirePos, int count) {
            this.expirePos = expirePos;
            this.count = count;
        }
    }

    public int getMinimumMachineUses(
            int[] damage_position,
            int[] time,
            int machine_range,
            int machine_time) {

        int n = damage_position.length;

        Damage[] damages = new Damage[n];

        for (int i = 0; i < n; i++) {
            int requiredHits = (time[i] + machine_time - 1) / machine_time;
            damages[i] = new Damage(damage_position[i], requiredHits);
        }

        Arrays.sort(damages, Comparator.comparingInt(d -> d.pos));

        // we are keeping last index and active hits to remove hits once cross last index
        Queue<Event> active = new LinkedList<>();

        int activeHits = 0;
        int answer = 0;

        for (Damage d : damages) {
            // after crossing each last index remove the expired hits
            while (!active.isEmpty() && active.peek().expirePos < d.pos) {
                Event e = active.poll();
                activeHits -= e.count;
            }

            // if we can't repair with existing active hit
            if (activeHits < d.need) { //this if is not mandatory just not to fill the queue

                int extraRuns = d.need - activeHits;

                answer += extraRuns;
                activeHits += extraRuns;
                // Total position area covered by the current hit
                int expirePosition = d.pos + 2 * machine_range;

                active.offer(new Event(expirePosition, extraRuns));
            }
        }

        return answer;
    }

    static void main() {
        DamageRepair damageRepair = new DamageRepair();
        int[] damage_position = {1, 5, 9};
        int[] time            = {5, 9, 4};

        int machine_range = 3, machine_time  = 5;
        System.out.println("Expected = 2 & actual = " + damageRepair.getMinimumMachineUses(damage_position,time,machine_range,machine_time));

        int[] damage_position1 = {10};
        int[] time1            = {15};

        int machine_range1 = 5, machine_time1  = 5;
        System.out.println("Expected = 3 & actual = "+damageRepair.getMinimumMachineUses(damage_position1,time1,machine_range1,machine_time1));

        int[] damage_position2 = {1,2,3};
        int[] time2            = {5,5,5};

        int machine_range2 = 2, machine_time2  = 5;
        System.out.println("Expected = 1 & actual = "+damageRepair.getMinimumMachineUses(damage_position2,time2,machine_range2,machine_time2));

        int[] damage_position9 = {1,2,3};
        int[] time9            = {15,5,5};

        int machine_range9 = 1, machine_time9  = 5;
        System.out.println("Expected = 3 & actual = "+damageRepair.getMinimumMachineUses(damage_position9,time9,machine_range9,machine_time9));

        int[] damage_position3 = {1,4,7};
        int[] time3            = {5,5,5};

        int machine_range3 = 3, machine_time3  = 5;
        System.out.println("Expected = 1 & actual = "+damageRepair.getMinimumMachineUses(damage_position3,time3,machine_range3,machine_time3));

        int[] damage_position4 = {5};
        int[] time4            = {100};

        int machine_range4 = 3 ,machine_time4  = 10;
        System.out.println("Expected = 10 & actual = "+damageRepair.getMinimumMachineUses(damage_position4,time4,machine_range4,machine_time4));

        int[] damage_position5 = {10,2,6};
        int[] time5            = {5,5,5};

        int machine_range5 = 2, machine_time5  = 5;
        System.out.println("Expected = 2 & actual = "+damageRepair.getMinimumMachineUses(damage_position5,time5,machine_range5,machine_time5));

        int[] damage_position6 = {1,3,5};
        int[] time6            = {5,5,5};

        int machine_range6 = 2, machine_time6  = 5;
        System.out.println("Expected = 1 & actual = "+damageRepair.getMinimumMachineUses(damage_position6,time6,machine_range6,machine_time6));

        int[] damage_position7 = {1,100,200};
        int[] time7            ={5,5,5};

        int machine_range7 = 1, machine_time7  = 5;
        System.out.println("Expected = 3 & actual = "+damageRepair.getMinimumMachineUses(damage_position7,time7,machine_range7,machine_time7));

    }
}
