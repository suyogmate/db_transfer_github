function loadTables() {

    const sourceId = document.getElementById("sourceDb").value;
    const schema = document.getElementById("schema").value;
    const tableSelect = document.getElementById("tables");

    tableSelect.innerHTML = "";

    if (!sourceId) return;

    let url = "/migration/tables/" + sourceId;
    if (schema) {
        url += "?schema=" + encodeURIComponent(schema);
    }

    fetch(url)
        .then(res => res.json())
        .then(data => {
            data.forEach(t => {
                const opt = document.createElement("option");
                opt.value = t;
                opt.text = t;
                tableSelect.appendChild(opt);
            });
        })
        .catch(err => {
            console.error("Failed to load tables", err);
            alert("Failed to load tables");
        });
}
