
package part1;

/**
 *Student NumberST10464979:
 * Full Name DeaconVollenhoven: 
 * Assignment part2 continue:
 * 
 * 
 */
public class Main {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
         Registration registration = new Registration();
         Login login = new Login(registration);
        login.setVisible(true);
    }
    
}
