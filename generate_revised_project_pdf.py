from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import cm
from reportlab.platypus import (
    SimpleDocTemplate,
    Paragraph,
    Spacer,
    Table,
    TableStyle,
    PageBreak,
)


OUTPUT = "Projet Android 2026 - version revisee.pdf"


def p(text, style):
    return Paragraph(text.replace("\n", "<br/>"), style)


styles = getSampleStyleSheet()
styles.add(
    ParagraphStyle(
        name="TitleCenter",
        parent=styles["Title"],
        alignment=TA_CENTER,
        fontName="Helvetica-Bold",
        fontSize=20,
        leading=24,
        spaceAfter=18,
    )
)
styles.add(
    ParagraphStyle(
        name="Section",
        parent=styles["Heading1"],
        fontName="Helvetica-Bold",
        fontSize=14,
        leading=18,
        textColor=colors.HexColor("#1F4E79"),
        spaceBefore=12,
        spaceAfter=8,
    )
)
styles.add(
    ParagraphStyle(
        name="SubSection",
        parent=styles["Heading2"],
        fontName="Helvetica-Bold",
        fontSize=12,
        leading=15,
        textColor=colors.HexColor("#333333"),
        spaceBefore=8,
        spaceAfter=5,
    )
)
styles.add(
    ParagraphStyle(
        name="BodyClean",
        parent=styles["BodyText"],
        fontName="Helvetica",
        fontSize=10,
        leading=13,
        spaceAfter=7,
    )
)


doc = SimpleDocTemplate(
    OUTPUT,
    pagesize=A4,
    rightMargin=2 * cm,
    leftMargin=2 * cm,
    topMargin=1.7 * cm,
    bottomMargin=1.7 * cm,
)

story = []
story.append(p("Projet IHM 2026", styles["TitleCenter"]))
story.append(p(
    "Type d’usage : application mobile de signalement et de consultation d’incidents routiers. "
    "L’application permet de signaler un accident depuis une carte, de compléter les informations principales, "
    "de joindre une photo, puis de consulter les accidents sous forme de carte, liste et détail.",
    styles["BodyClean"],
))
story.append(p(
    "Idée générale : une application inspirée des applications de navigation collaboratives, mais limitée à un "
    "prototype réalisable dans le cadre du projet Android. Le système ne gère pas de comptes, pas de serveur distant "
    "et pas de vrai dispatch secours. Il se concentre sur la saisie locale, la carte, les notifications locales et "
    "le suivi simple des incidents.",
    styles["BodyClean"],
))

story.append(p("Utilisateurs cibles", styles["Section"]))
story.append(p(
    "Les utilisateurs visés sont des conducteurs ou usagers de la route capables de signaler un accident, "
    "mais aussi des personnes qui consultent les incidents pour adapter leur trajet ou aider si elles sont proches.",
    styles["BodyClean"],
))

personas = [
    [
        "Persona 1 : Julien",
        "34 ans",
        "Ingénieur informatique",
        "Conducteur et contributeur",
        "Utilisateur technophile, habitué aux applications mobiles et aux cartes GPS.",
        "Signaler rapidement un incident routier avec une localisation précise.",
        "Cliquer sur la carte, décrire l’accident, ajouter une photo si besoin, valider le signalement et voir l’accident apparaître sur la carte.",
        "À l’aise avec la technologie ; utilise souvent les cartes.",
        "Peu de temps pour interagir lorsqu’il est sur la route.",
    ],
    [
        "Persona 2 : Jacqueline",
        "67 ans",
        "Médecin retraitée",
        "Utilisatrice qui consulte les incidents",
        "Conductrice prudente, moins à l’aise avec la technologie mais attentive aux situations d’urgence.",
        "Être informée des incidents proches pour adapter son trajet ou aider si la situation le permet.",
        "Consulter la carte, ouvrir la liste des incidents, lire les détails et comprendre le protocole de sécurité.",
        "Expérience médicale ; sens des responsabilités.",
        "Moins à l’aise avec les applications complexes ; peut être gênée par trop d’informations.",
    ],
    [
        "Persona 3 : Marc",
        "32 ans",
        "Livreur express indépendant",
        "Conducteur exposé aux incidents",
        "Conducteur régulier en zone urbaine et périurbaine.",
        "Signaler rapidement un problème pendant sa tournée et garder une trace claire de l’incident.",
        "Créer un signalement avec localisation, statut, description et photo. Consulter ensuite le détail de l’incident.",
        "Habitué aux applications GPS ; réactif.",
        "Stress, fatigue, temps limité pendant les livraisons.",
    ],
]

story.append(p("Personas", styles["Section"]))
for persona in personas:
    story.append(p(persona[0], styles["SubSection"]))
    data = [
        [p("Âge", styles["BodyClean"]), p(persona[1], styles["BodyClean"])],
        [p("Profession", styles["BodyClean"]), p(persona[2], styles["BodyClean"])],
        [p("Rôle", styles["BodyClean"]), p(persona[3], styles["BodyClean"])],
        [p("Profil", styles["BodyClean"]), p(persona[4], styles["BodyClean"])],
        [p("Objectif", styles["BodyClean"]), p(persona[5], styles["BodyClean"])],
        [p("Besoins", styles["BodyClean"]), p(persona[6], styles["BodyClean"])],
        [p("Points forts", styles["BodyClean"]), p(persona[7], styles["BodyClean"])],
        [p("Points faibles", styles["BodyClean"]), p(persona[8], styles["BodyClean"])],
    ]
    table = Table(data, colWidths=[3.2 * cm, 11.6 * cm])
    table.setStyle(TableStyle([
        ("BACKGROUND", (0, 0), (0, -1), colors.HexColor("#EAF2F8")),
        ("GRID", (0, 0), (-1, -1), 0.3, colors.HexColor("#B5C7D3")),
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("FONTNAME", (0, 0), (0, -1), "Helvetica-Bold"),
        ("FONTSIZE", (0, 0), (-1, -1), 9),
        ("LEADING", (0, 0), (-1, -1), 11),
        ("LEFTPADDING", (0, 0), (-1, -1), 6),
        ("RIGHTPADDING", (0, 0), (-1, -1), 6),
        ("TOPPADDING", (0, 0), (-1, -1), 5),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 5),
    ]))
    story.append(table)
    story.append(Spacer(1, 8))

story.append(PageBreak())
story.append(p("Matrice des tâches", styles["Section"]))
matrix = [
    ["Tâche", "Julien", "Jacqueline", "Marc"],
    ["Consulter la carte des incidents", "Fréquent", "Fréquent", "Parfois"],
    ["Signaler un accident depuis la carte", "Fréquent", "Rare", "Fréquent"],
    ["Remplir le formulaire d’incident", "Fréquent", "Rare", "Fréquent"],
    ["Ajouter une photo", "Parfois", "Rare", "Parfois"],
    ["Consulter le détail d’un incident", "Parfois", "Fréquent", "Parfois"],
    ["Changer le statut d’un incident", "Parfois", "Rare", "Parfois"],
    ["Recevoir une notification locale après ajout", "Fréquent", "Parfois", "Fréquent"],
]
table = Table(matrix, colWidths=[7.0 * cm, 2.6 * cm, 2.9 * cm, 2.6 * cm])
table.setStyle(TableStyle([
    ("BACKGROUND", (0, 0), (-1, 0), colors.HexColor("#1F4E79")),
    ("TEXTCOLOR", (0, 0), (-1, 0), colors.white),
    ("GRID", (0, 0), (-1, -1), 0.3, colors.HexColor("#B5C7D3")),
    ("FONTNAME", (0, 0), (-1, 0), "Helvetica-Bold"),
    ("FONTSIZE", (0, 0), (-1, -1), 8.5),
    ("VALIGN", (0, 0), (-1, -1), "TOP"),
    ("ROWBACKGROUNDS", (0, 1), (-1, -1), [colors.white, colors.HexColor("#F7FBFD")]),
]))
story.append(table)

story.append(p("Liste de tâches", styles["Section"]))
tasks = [
    ("T1 - Consulter la carte", "Visualiser les accidents existants.", "Ouvrir l’application, accéder à la carte, lire les marqueurs.", "Titre, position GPS, statut."),
    ("T2 - Signaler un incident", "Créer un accident depuis un point de la carte.", "Cliquer sur la carte, ouvrir le formulaire, saisir titre et description, choisir le statut, choisir ville ou autoroute, valider.", "Coordonnées, type d’accident, heure, statut, description."),
    ("T3 - Ajouter une photo", "Enrichir le signalement.", "Demander la permission caméra, prendre une photo, associer l’image à l’incident.", "Chemin de la photo, permission caméra."),
    ("T4 - Consulter les détails", "Comprendre un incident.", "Cliquer sur un marqueur ou un élément de la liste, lire le titre, l’heure, le statut, la description et le protocole.", "Incident sélectionné, protocole urbain ou autoroute."),
    ("T5 - Mettre à jour un statut", "Suivre l’évolution simple d’un incident.", "Ouvrir la liste, cliquer sur le statut, notifier le modèle, rafraîchir l’affichage.", "Ancien statut, nouveau statut."),
    ("T6 - Revenir à la carte", "Fermer les écrans ouverts au-dessus de la carte.", "Appuyer sur fermer ou cliquer sur le fond de la popup.", "Fragment actif, menu actif."),
]
task_data = [["ID / tâche", "Objectif", "Sous-tâches", "Informations traitées"]]
for row in tasks:
    task_data.append([p(row[0], styles["BodyClean"]), p(row[1], styles["BodyClean"]), p(row[2], styles["BodyClean"]), p(row[3], styles["BodyClean"])])
table = Table(task_data, colWidths=[3.4 * cm, 3.4 * cm, 5.3 * cm, 3.0 * cm])
table.setStyle(TableStyle([
    ("BACKGROUND", (0, 0), (-1, 0), colors.HexColor("#1F4E79")),
    ("TEXTCOLOR", (0, 0), (-1, 0), colors.white),
    ("GRID", (0, 0), (-1, -1), 0.3, colors.HexColor("#B5C7D3")),
    ("FONTNAME", (0, 0), (-1, 0), "Helvetica-Bold"),
    ("FONTSIZE", (0, 0), (-1, 0), 8.5),
    ("VALIGN", (0, 0), (-1, -1), "TOP"),
]))
story.append(table)

story.append(PageBreak())
story.append(p("Modélisation des tâches", styles["Section"]))
story.append(p(
    "ApplicationSecu ::= ConsulterCarte | SignalerIncident | ConsulterListe | ConsulterDetail<br/><br/>"
    "SignalerIncident ::= SelectionnerPosition + RemplirFormulaire + [AjouterPhoto] + Valider + NotificationLocale<br/><br/>"
    "ConsulterIncident ::= OuvrirCarte | OuvrirListe + SelectionnerIncident + LireDetail<br/><br/>"
    "MettreAJourIncident ::= OuvrirListe + SelectionnerStatut + ChangerStatut + RafraichirAffichage<br/><br/>"
    "RetourCarte ::= FermerBouton | ClicFondPopup",
    styles["BodyClean"],
))

story.append(p("Scénario 1 : Julien signale un accident", styles["Section"]))
story.append(p(
    "Julien conduit et remarque un accident sur une route en ville. Lorsqu’il est arrêté en sécurité, il ouvre "
    "l’application et touche la carte à l’endroit de l’accident. Le formulaire s’affiche. Il saisit un titre, "
    "ajoute une description courte, choisit le statut de l’incident et laisse le mode urbain. Il essaie d’abord "
    "de prendre une photo, puis revient en arrière et choisit finalement une image déjà présente dans sa galerie. "
    "Il valide ensuite le signalement. L’application ajoute l’accident à la liste, place un marqueur sur la carte "
    "et affiche une notification locale de confirmation.",
    styles["BodyClean"],
))
story.append(p(
    "<b>Pertinence :</b> ce scénario montre le cœur de l’application pour Julien. Il utilise la carte, le formulaire, "
    "la localisation, la caméra, le choix d’image depuis la galerie, le pattern Factory pour créer le bon type "
    "d’incident, puis la notification locale. C’est réaliste avec les fonctionnalités déjà présentes dans le projet.",
    styles["BodyClean"],
))

story.append(p("Scénario 2 : Jacqueline consulte un accident proche", styles["Section"]))
story.append(p(
    "Jacqueline ouvre l’application avant de prendre la route. Elle consulte la carte et remarque un marqueur proche "
    "de son trajet. En passant devant le site, elle constate que l’accident est en cours de dégagement et que le "
    "statut devrait donc être en <i>clearing</i>. Elle ouvre la liste des incidents, sélectionne l’accident, modifie "
    "son statut puis ajoute une photo depuis son téléphone pour montrer l’état réel de la situation. Elle consulte "
    "ensuite le détail mis à jour avant de revenir à la carte.",
    styles["BodyClean"],
))
story.append(p(
    "<b>Pertinence :</b> ce scénario correspond à une utilisatrice moins technophile. Il montre que l’application "
    "peut être utilisée simplement pour consulter, corriger et enrichir une situation réelle. La carte, la liste, "
    "la mise à jour du statut, l’ajout de photo et l’écran détail répondent directement aux besoins de Jacqueline.",
    styles["BodyClean"],
))

doc.build(story)
print(OUTPUT)
