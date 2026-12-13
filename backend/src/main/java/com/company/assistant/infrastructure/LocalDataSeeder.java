package com.company.assistant.infrastructure;

import com.company.assistant.application.DocumentIngestionService;
import com.company.assistant.domain.repository.DocumentRepository;
import com.company.assistant.infrastructure.auth.JdbcUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Contenu initial de l'application (mode local, sans Docker), inséré une seule fois :
 * corpus de procédures par département + comptes agents de démonstration.
 */
@Component
@Profile("!prod")
public class LocalDataSeeder implements CommandLineRunner {

    private final DocumentIngestionService ingestion;
    private final DocumentRepository documents;
    private final JdbcUserRepository users;

    public LocalDataSeeder(DocumentIngestionService ingestion, DocumentRepository documents,
                           JdbcUserRepository users) {
        this.ingestion = ingestion;
        this.documents = documents;
        this.users = users;
    }

    @Override
    public void run(String... args) {
        seedUsers();
        java.util.Set<String> existingTitles = documents.findAll().stream()
                .map(com.company.assistant.domain.model.Document::getTitle)
                .collect(java.util.stream.Collectors.toSet());

        seed(existingTitles, "Guide de résiliation anticipée", "Service Client", "Résiliation", "Particulier",
                "Guide_Résiliation.pdf", """
                Procédure de résiliation anticipée d'un abonnement.
                Étape 1 : vérifier la date de début du contrat et la durée d'engagement du client.
                Étape 2 : vérifier les conditions d'engagement : si le client est encore engagé, des frais de résiliation anticipée peuvent s'appliquer.
                Étape 3 : identifier les éventuels frais de résiliation et informer le client du montant exact avant confirmation.
                Étape 4 : appliquer la procédure correspondant au contrat du client et lui envoyer une confirmation écrite.
                Exception : si le client justifie un motif légitime (déménagement, décès, perte d'emploi), les frais de résiliation anticipée sont abandonnés.
                """);

        seed(existingTitles, "Traitement des réclamations clients", "Service Client", "Réclamation", "Particulier",
                "Guide_Reclamations.pdf", """
                Procédure de traitement d'une réclamation client.
                Étape 1 : enregistrer la réclamation du client dans le système de suivi dès sa réception.
                Étape 2 : accuser réception auprès du client sous 48 heures ouvrées.
                Étape 3 : analyser la réclamation et identifier le service responsable du problème signalé.
                Étape 4 : proposer une réponse au client dans un délai maximum de dix jours ouvrés.
                Étape 5 : clôturer la réclamation uniquement après confirmation de satisfaction du client.
                Si le client conteste la réponse, son dossier est escaladé au responsable du service client.
                """);

        seed(existingTitles, "Remboursement d'un client", "Service Client", "Remboursement", "Particulier",
                "Procedure_Remboursement.pdf", """
                Procédure de remboursement d'un client.
                Étape 1 : vérifier que la demande de remboursement est conforme aux conditions générales de vente.
                Étape 2 : contrôler l'identité du client et le justificatif d'achat ou de paiement.
                Étape 3 : valider le montant du remboursement auprès du service financier si le montant dépasse le seuil autorisé.
                Étape 4 : exécuter le remboursement sur le moyen de paiement d'origine du client.
                Étape 5 : informer le client par écrit de la confirmation et du délai de réception des fonds.
                Un remboursement ne peut jamais être effectué vers un moyen de paiement différent de celui utilisé par le client.
                """);

        seed(existingTitles, "Mise à jour des coordonnées client", "Service Client", "Coordonnées", "Particulier",
                "Procedure_Coordonnee.pdf", """
                Procédure de mise à jour des coordonnées d'un client.
                Étape 1 : vérifier l'identité du client avant toute modification de ses coordonnées.
                Étape 2 : saisir la nouvelle adresse, le nouveau numéro de téléphone ou l'adresse électronique dans le dossier client.
                Étape 3 : confirmer la modification au client sur l'ancien et le nouveau canal de contact.
                Étape 4 : vérifier que les documents de facturation utilisent les nouvelles coordonnées.
                """);

        seed(existingTitles, "Procédure de congé parental", "Ressources Humaines", "Congé", "Employé",
                "Procedure_Conge_Parental.pdf", """
                Procédure de demande de congé parental pour les employés.
                Étape 1 : l'employé transmet sa demande écrite au service des ressources humaines au moins deux mois avant la date souhaitée.
                Étape 2 : les ressources humaines vérifient l'ancienneté du salarié et l'âge de l'enfant concerné.
                Étape 3 : un entretien est organisé pour définir les dates de début et de fin du congé parental.
                Étape 4 : les ressources humaines confirment l'accord par écrit et transmettent le dossier au service paie.
                Le congé parental peut être renouvelé tant que l'enfant a moins de trois ans.
                """);

        seed(existingTitles, "Demande de formation", "Ressources Humaines", "Formation", "Employé",
                "Procedure_Formation.pdf", """
                Procédure de demande de formation pour un employé.
                Étape 1 : l'employé et son responsable remplissent le formulaire de demande de formation en précisant l'objectif professionnel.
                Étape 2 : le responsable hiérarchique valide la pertinence de la formation par rapport au poste occupé.
                Étape 3 : les ressources humaines vérifient le budget formation disponible et inscrivent l'employé à la session choisie.
                Étape 4 : à l'issue de la formation, l'employé transmet l'attestation de présence aux ressources humaines.
                """);

        seed(existingTitles, "Mot de passe oublié", "Informatique", "Compte", "Employé",
                "Procedure_MotDePasse.pdf", """
                Procédure de réinitialisation d'un mot de passe oublié.
                Étape 1 : vérifier l'identité de l'utilisateur qui demande la réinitialisation de son mot de passe.
                Étape 2 : envoyer le lien de réinitialisation du mot de passe sur l'adresse électronique professionnelle de l'utilisateur.
                Étape 3 : l'utilisateur définit un nouveau mot de passe conforme à la politique de sécurité en vigueur.
                Étape 4 : confirmer le succès de la connexion et vérifier que l'ancien mot de passe ne fonctionne plus.
                Le support informatique ne connaît jamais le mot de passe de l'utilisateur et ne doit jamais le demander.
                """);

        seed(existingTitles, "Restauration de sauvegarde serveur", "Informatique", "Sauvegarde", "Employé",
                "Procedure_Restauration.pdf", """
                Procédure de restauration d'une sauvegarde serveur.
                Étape 1 : identifier le serveur concerné par la panne et la dernière sauvegarde valide disponible.
                Étape 2 : arrêter le service affecté avant de lancer la restauration depuis la sauvegarde.
                Étape 3 : lancer la restauration des données depuis la dernière sauvegarde valide.
                Étape 4 : vérifier l'intégrité des données restaurées avec l'équipe responsable du service.
                Étape 5 : redémarrer le service et confirmer le retour à un fonctionnement normal auprès des utilisateurs.
                Ne jamais écraser la dernière sauvegarde valide sans avoir vérifié sa restauration complète.
                """);

        seed(existingTitles, "Accès VPN pour les employés", "Informatique", "Réseau", "Employé",
                "Procedure_VPN.pdf", """
                Procédure d'activation de l'accès VPN pour un employé en télétravail.
                Étape 1 : le responsable de l'employé valide la demande d'accès VPN auprès du service informatique.
                Étape 2 : le service informatique crée le compte VPN de l'employé et active l'authentification renforcée.
                Étape 3 : l'employé installe le client VPN fourni par l'entreprise sur son poste de travail.
                Étape 4 : un premier test de connexion est réalisé avec le support informatique.
                L'accès VPN est désactivé dès la fin de la mission ou du contrat de l'employé.
                """);

        seed(existingTitles, "Note de frais professionnel", "Finance", "Remboursement", "Employé",
                "Procedure_NoteDeFrais.pdf", """
                Procédure de remboursement d'une note de frais professionnel.
                Étape 1 : l'employé soumet sa note de frais accompagnée des justificatifs de paiement originaux.
                Étape 2 : le responsable hiérarchique vérifie la conformité et les plafonds en vigueur puis valide la demande.
                Étape 3 : le service financier contrôle les justificatifs et rejette toute dépense non conforme.
                Étape 4 : le remboursement est effectué sur le compte bancaire de l'employé lors de la paie suivante.
                Les frais de repas, de déplacement et d'hébergement suivent les barèmes internes en vigueur.
                """);
    }

    private void seed(java.util.Set<String> existingTitles, String title, String department, String category,
                      String clientType, String fileName, String text) {
        if (!existingTitles.contains(title)) {
            ingestion.indexText(title, department, category, clientType, fileName, text);
        }
    }

    private void seedUsers() {
        if (users.exists()) return;
        users.createUser("admin@company.local", "Administrateur", "Direction", "ADMIN", "admin123");
        users.createUser("agent.sc@company.local", "Agent Service Client", "Service Client", "AGENT", "agent123");
        users.createUser("agent.rh@company.local", "Agent RH", "Ressources Humaines", "AGENT", "agent123");
        users.createUser("agent.info@company.local", "Agent Informatique", "Informatique", "AGENT", "agent123");
        users.createUser("agent.fin@company.local", "Agent Finance", "Finance", "AGENT", "agent123");
    }
}
