// Sans ce script, la commande fonctionne encore : les quantités sont de simples champs.
const euros = n => n.toLocaleString('fr-FR', { style: 'currency', currency: 'EUR' });
const $ = id => document.getElementById(id);
const simple = t => t.normalize('NFD').replace(/\p{M}/gu, '').toLowerCase();
const commande = $('commande');

function calculer() {
	$('choix').textContent = '';
	let total = 0;
	for (const li of commande.querySelectorAll('.plats li')) {
		const champ = li.querySelector('input');
		if (!champ) continue;
		const quantite = Math.min(Math.max(parseInt(champ.value) || 0, 0), champ.max);
		li.classList.toggle('choisi', quantite > 0);
		champ.parentNode.classList.toggle('zero', !quantite);
		if (!quantite) continue;
		const prix = quantite * li.dataset.prix;
		total += prix;
		const ligne = document.createElement('li');
		for (const [balise, texte] of [['b', quantite], ['span', li.querySelector('h3').firstChild.textContent], ['span', euros(prix)]])
			ligne.append(Object.assign(document.createElement(balise), { textContent: texte }));
		$('choix').append(ligne);
	}
	const mode = commande.querySelector('[name=livraison]:checked');
	const tarif = Number(mode?.dataset.tarif || 0);
	$('adresse').hidden = mode?.dataset.type !== 'domicile';
	$('adresse').querySelector('input').required = !$('adresse').hidden;
	$('vide').hidden = total > 0;
	$('barre').hidden = !total;
	$('frais').hidden = !tarif || !total;
	$('frais').querySelector('dd').textContent = euros(tarif);
	if (total) total += tarif;
	$('total').textContent = $('barre').querySelector('strong').textContent = euros(total);
	$('total-haut').textContent = total ? euros(total) : 'Panier';
}

function filtrer() {
	const texte = simple($('recherche').value.trim());
	let trouves = 0;
	for (const section of commande.querySelectorAll('.carte section')) {
		let reste = 0;
		for (const li of section.querySelectorAll('.plats li')) {
			li.hidden = !simple(li.querySelector('h3').textContent + li.querySelector('h3 + p').textContent).includes(texte) || ($('vegetarien').checked && li.dataset.vegetarien !== 'true');
			reste += !li.hidden;
		}
		section.hidden = !reste;
		trouves += reste;
	}
	$('aucun').hidden = trouves > 0;
}

if (commande) {
	const fiche = $('fiche');
	let plat;
	commande.addEventListener('click', e => {
		const pas = e.target.closest('[data-pas]');
		if (pas) {
			const champ = pas.parentNode.querySelector('input');
			pas.dataset.pas > 0 ? champ.stepUp() : champ.stepDown();
			calculer();
		}
		const visuel = e.target.closest('[data-fiche]');
		if (visuel) {
			plat = visuel.closest('li');
			const image = fiche.querySelector('.visuel');
			image.className = visuel.className;
			image.replaceChildren(visuel.querySelector('.plat').cloneNode(true));
			$('fiche-nom').textContent = plat.querySelector('h3').firstChild.textContent;
			fiche.querySelector('.texte').textContent = plat.querySelector('h3 + p').textContent;
			const allergenes = plat.querySelector('.allergenes').textContent;
			fiche.querySelector('.contient').hidden = !allergenes;
			fiche.querySelector('.contient span').textContent = 'Contient : ' + allergenes;
			fiche.querySelector('.achat strong').textContent = euros(Number(plat.dataset.prix));
			fiche.querySelector('[data-ajouter]').hidden = !plat.querySelector('input');
			fiche.showModal();
		}
	});
	fiche.querySelector('[data-ajouter]').addEventListener('click', () => { plat.querySelector('input').stepUp(); calculer(); fiche.close(); });
	commande.addEventListener('input', calculer);
	$('recherche').addEventListener('input', filtrer);
	$('recherche').addEventListener('keydown', e => { if (e.key === 'Enter') e.preventDefault(); }); // ne pas envoyer la commande
	$('vegetarien').addEventListener('change', filtrer);
	$('effacer').addEventListener('click', () => { $('recherche').value = ''; $('vegetarien').checked = false; filtrer(); });
	const liens = [...document.querySelectorAll('.filtres nav a')];
	const suivre = () => {
		const visible = liens.filter(a => $(a.hash.slice(1)).getBoundingClientRect().top < 260).pop() ?? liens[0];
		liens.forEach(a => a.classList.toggle('actif', a === visible));
	};
	addEventListener('scroll', suivre, { passive: true });
	suivre();
	calculer();
}

// Recherche dans un tableau
document.querySelectorAll('[data-filtre]').forEach(champ => champ.addEventListener('input', () => {
	const table = $(champ.dataset.filtre);
	const lignes = [...table.tBodies[0].rows];
	lignes.forEach(l => { l.hidden = !simple(l.textContent).includes(simple(champ.value.trim())); });
	table.closest('.bloc').querySelector('.vide').hidden = lignes.some(l => !l.hidden);
}));

// Aperçu de la photo pendant la saisie de son adresse
$('image')?.addEventListener('change', e => {
	const image = Object.assign(new Image(), { className: 'plat', alt: '', src: e.target.value.startsWith('https://') ? e.target.value : '' });
	document.querySelector('.apercu').replaceChildren(image);
});

// Une zone « en direct » se recharge seule, sauf si quelqu'un est en train d'agir dedans
const direct = document.querySelector('[data-direct]');
if (direct) setInterval(async () => {
	if (document.hidden || document.querySelector('dialog[open]') || direct.contains(document.activeElement)) return;
	try {
		const r = await fetch(location.href);
		if (!r.ok || r.redirected) return;
		const neuf = new DOMParser().parseFromString(await r.text(), 'text/html').getElementById(direct.id);
		if (neuf && neuf.innerHTML !== direct.innerHTML) direct.innerHTML = neuf.innerHTML;
	} catch { /* réseau coupé : on réessaie au prochain tour */ }
}, 10000);

// Confirmation avant une action définitive
function confirmer(bouton) {
	const d = document.createElement('dialog');
	const texte = Object.assign(document.createElement('p'), { textContent: bouton.dataset.confirmer });
	const non = Object.assign(document.createElement('button'), { className: 'bouton', textContent: 'Garder' });
	const oui = Object.assign(document.createElement('button'), { className: 'bouton fort', textContent: bouton.dataset.bouton });
	const actions = Object.assign(document.createElement('div'), { className: 'actions' });
	actions.append(non, oui);
	d.append(texte, actions);
	d.addEventListener('close', () => d.remove());
	non.addEventListener('click', () => d.close());
	oui.addEventListener('click', () => { d.close(); bouton.form.requestSubmit(Object.assign(bouton, { accepte: true })); });
	document.body.append(d);
	d.showModal();
}

document.addEventListener('click', e => {
	const bouton = e.target.closest('button');
	if (bouton?.dataset.confirmer && !bouton.accepte) { e.preventDefault(); confirmer(bouton); }
	if (bouton && 'imprimer' in bouton.dataset) print();
	if (bouton && 'fermer' in bouton.dataset) bouton.closest('dialog').close();
	if (bouton && 'themeBascule' in bouton.dataset) basculerTheme();
	if (e.target.tagName === 'DIALOG') { // clic sur le fond, pas dans la marge de la fenêtre
		const r = e.target.getBoundingClientRect();
		if (e.clientX < r.left || e.clientX > r.right || e.clientY < r.top || e.clientY > r.bottom) e.target.close();
	}
});
