// lu avant l'affichage pour éviter un éclair blanc
function lireTheme() { try { return localStorage.getItem('theme'); } catch { return null; } }
document.documentElement.dataset.theme = lireTheme() ?? 'clair';
function basculerTheme() {
	const suivant = document.documentElement.dataset.theme === 'sombre' ? 'clair' : 'sombre';
	document.documentElement.dataset.theme = suivant;
	try { localStorage.setItem('theme', suivant); } catch { /* navigation privée */ }
}
