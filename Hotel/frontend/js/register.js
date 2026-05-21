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
                email
                + ","
                + password
                + ","
                + name
        }
    )
        .then(r => r.json())
        .then(data => {

            alert(
                data.message
            );
        });
}