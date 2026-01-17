function startMigration() {

    const tablesSelect = document.getElementById("tables");
    const selectedTables = Array.from(tablesSelect.selectedOptions)
                                .map(o => o.value);

    if (selectedTables.length === 0) {
        alert("Please select at least one table");
        return;
    }

    const payload = {
        sourceConnectionId: document.getElementById("sourceDb").value,
        targetConnectionId: document.getElementById("targetDb").value,
        schemaName: document.getElementById("schema").value,
        tableNames: selectedTables   // ✅ ARRAY
    };

    fetch("/migration/start", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
    })
    .then(res => {
        if (!res.ok) throw new Error("Failed to start migration");
        console.log("Migration started");
    })
    .catch(err => alert(err.message));
}
