let userId =
    localStorage.getItem(
        "userId"
    );

console.log(userId);

if (
    userId == null
) {

    location.href =
        "login.html";
}

loadRooms();

function loadRooms() {

    fetch(
        "http://localhost:8888/rooms"
    )

        .then(response => response.json())

        .then(data => {

            let type =
                document.getElementById(
                    "filter-type"
                ).value;

            let maxPrice =
                document.getElementById(
                    "filter-price"
                ).value;

            let filtered =
                data.filter(room => {

                    let typeOk = true;

                    let priceOk = true;

                    if (type !== "") {

                        typeOk =
                            room.type.toLowerCase()
                            ===
                            type.toLowerCase();
                    }

                    if (maxPrice !== "") {

                        priceOk =
                            room.price
                            <=
                            Number(maxPrice);
                    }

                    return (
                        typeOk
                        &&
                        priceOk
                    );
                });

            let container =
                document.getElementById(
                    "rooms-container"
                );

            container.innerHTML = "";

            filtered.forEach(room => {

                container.innerHTML += `

                    <div class="room-card">

                        <h2>
                            ${room.title}
                        </h2>

                        <p>
                            Type:
                            ${room.type}
                        </p>

                        <p>
                            Price:
                            ${room.price}
                        </p>

                        <input
                            type="date"
                            id="start-${room.id}"
                        >

                        <input
                            type="date"
                            id="end-${room.id}"
                        >

                        <button
                            onclick="bookRoom(${room.id})"
                        >

                            Book

                        </button>

                    </div>
                `;
            });
        });
}

function bookRoom(roomId) {

    let startDate =
        document.getElementById(
            `start-${roomId}`
        ).value;

    let endDate =
        document.getElementById(
            `end-${roomId}`
        ).value;

    let userId =
        localStorage.getItem(
            "userId"
        );

    fetch(
        "http://localhost:8888/book",
        {
            method: "POST",

            body:
                userId
                + ","
                + roomId
                + ","
                + startDate
                + ","
                + endDate
        }
    )
        .then(r => r.json())

        .then(data => {

            console.log(data);

            if (data.success) {

                alert(
                    "Booking successful"
                );

            } else {

                alert(
                    data.message
                );
            }
        });
}