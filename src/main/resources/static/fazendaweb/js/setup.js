const formSetup = document.getElementById('setupForm');
const submitSetup = formSetup.querySelector('[type=submit]');
submitSetup.disabled = false;

formSetup.addEventListener('submit', async event => {
    event.preventDefault();
    if (submitSetup.disabled) return;
    const { api, toast } = AgroCicloAPI;
    const { token, ...dados } = Object.fromEntries(new FormData(formSetup));
    dados.areaHectares = Number(dados.areaHectares);
    submitSetup.disabled = true;
    try {
        await api('/api/setup/inicial', {
            method: 'POST',
            headers: { 'X-Setup-Token': token },
            body: JSON.stringify(dados),
        });
        location.assign('/fazendaweb/login.html?setup');
    } catch (error) {
        toast(error.message, true);
        submitSetup.disabled = false;
    }
});
