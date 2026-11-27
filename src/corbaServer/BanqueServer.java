package cobraServer;

import org.omg.CORBA.ORB;
import org.omg.PortableServer.POA;
import org.omg.PortableServer.POAHelper;
import Service.BanqueImpl;

import javax.naming.Context;
import javax.naming.InitialContext;
import java.util.Hashtable;

public class BanqueServer {
    public static void main(String[] args) {
        try {
            // a. Initialiser l'ORB
            ORB orb = ORB.init(args, null);

            // b. RootPOA + activation du POAManager
            POA rootPOA = POAHelper.narrow(orb.resolve_initial_references("RootPOA"));
            rootPOA.the_POAManager().activate();

            // c. Annuaire JNDI (lit jndi.properties)
            Hashtable<String, Object> env = new Hashtable<>();
            env.put("java.naming.corba.orb", orb);
            Context ctx = new InitialContext(env);

            // d. Créer le servant
            BanqueImpl servant = new BanqueImpl();

            // e. Enregistrer la référence dans l'annuaire
            org.omg.CORBA.Object ref = rootPOA.servant_to_reference(servant);
            ctx.rebind("BanqueService", ref);
            System.out.println("Serveur prêt, en attente des clients...");

            // f. Attendre les requêtes
            orb.run();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}