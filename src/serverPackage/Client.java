package serverPackage;
import operationPackage.Operation;
import java.io.*;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicInteger;

public class Client implements Runnable {
    private Socket socket;
    private int numClient;
    private AtomicInteger compteurOperations;

    public Client(Socket socket, int numClient, AtomicInteger compteurOperations) {
        this.socket = socket;
        this.numClient = numClient;
        this.compteurOperations = compteurOperations;
    }

    public void run() {
        try (ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream())) {

            out.writeUTF("Bienvenue, vous êtes le client n°" + numClient);
            out.flush();

            while (true) {
                Operation op = (Operation) in.readObject();

                if (op.getOp1() == 0 && op.getOp2() == 0 && op.getOperateur() == '0') {
                    System.out.println("Client #" + numClient + " a quitté.");
                    break;
                }

                double resultat;
                String message;

                switch (op.getOperateur()) {
                    case '+': resultat = op.getOp1() + op.getOp2(); break;
                    case '-': resultat = op.getOp1() - op.getOp2(); break;
                    case '*': resultat = op.getOp1() * op.getOp2(); break;
                    case '/':
                        if (op.getOp2() != 0) resultat = (double) op.getOp1() / op.getOp2();
                        else {
                            out.writeUTF("Erreur : division par zéro !");
                            out.flush();
                            continue;
                        }
                        break;
                    default:
                        out.writeUTF("Erreur : opérateur invalide !");
                        out.flush();
                        continue;
                }
                int totalOps = compteurOperations.incrementAndGet();
                System.out.println("Client #" + numClient + " → Opération #" + totalOps);

                message = "Résultat = " + resultat + " (Total opérations : " + totalOps + ")";
                out.writeUTF(message);
                out.flush();
            }

        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Client #" + numClient + " déconnecté.");
        }
    }
}
