function register() {

    let name =
        document.getElementById(
            "name"
        ).value;

    let email =
        document.getElementById(
            "email"
        ).value;

    let password =
        document.getElementById(
            "password"
        ).value;

    fetch(
        "http://localhost:8888/register",
        {
            method: "POST",

            body:
                name
                + ","
                + email
                + ","
                + password
        }
    )
        .then(r => r.json())

        .then(data => {

            if (data.success) {

                alert(
                    "Account created"
                );

                location.href =
                    "login.html";

            } else {

                alert(
                    data.message
                );
            }
        });
}