db.createUser(
        {
            user: "appuser",
            pwd: "19102003",
            roles: [
                {
                    role: "readWrite",
                    db: "dhop_site"
                }
            ]
        }
);