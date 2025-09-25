db.getSiblingDB('admin').createUser({
    user: "appuser",
    pwd: "19102003",
    roles: [
        { role: "readWrite", db: "dhopsite" }
    ]
});
