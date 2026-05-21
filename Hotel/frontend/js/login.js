function login() {

    let email =
        document.getElementById(
            "email"
        ).value;

    let password =
        document.getElementById(
            "password"
        ).value;

    fetch(
        "http://localhost:8888/login",
        {
            method: "POST",

            body:
                email
                + ","
                + password
        }
    )
        .then(r => r.json())
        .then(data => {
            console.log(data);
            if (data.success) {

                localStorage.setItem(
                    "userId",
                    data.id
                );

                localStorage.setItem(
                    "userName",
                    data.name
                );

                localStorage.setItem(
                    "role",
                    data.role
                );

                alert(
                    "Успішний вхід"
                );

                if (data.role === "admin") {

                    location.href = "admin.html";

                } else {

                    location.href = "rooms.html";
                }

            } else {

                alert(
                    "Невірні дані"
                );
            }
        });
}