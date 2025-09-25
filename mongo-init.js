db.getSiblingDB('admin').crdockeateUser({
    user: "appuser",
    pwd: "19102003",
    roles: [
        { role: "readWrite", db: "dhopsite" }
    ]
});