loadRooms();

loadBookings();

function addRoom() {

    let title =
        document.getElementById(
            "title"
        ).value;

    let type =
        document.getElementById(
            "type"
        ).value;

        type =
            type.trim();

    let price =
        document.getElementById(
            "price"
        ).value;

    fetch(
        "http://localhost:8888/admin/rooms",
        {
            method: "POST",

            body:
                title
                + ","
                + type
                + ","
                + price
        }
    )
        .then(r => r.json())

        .then(data => {

            if (data.success) {

                alert("Room added");

                location.reload();
            }
        });
}

function loadRooms() {

    fetch(
        "http://localhost:8888/rooms"
    )
        .then(r => r.json())

        .then(data => {

            let container =
                document.getElementById(
                    "rooms"
                );

            container.innerHTML = "";

            data.forEach(room => {

                container.innerHTML += `

                    <div class="room-card">

                        <h3>
                            ${room.title}
                        </h3>

                        <p>
                            Type:
                            ${room.type}
                        </p>

                        <p>
                            Price:
                            ${room.price}
                        </p>

                        <button
                            onclick="deleteRoom(${room.id})"
                        >

                            Delete

                        </button>

                    </div>
                `;
            });
        });
}

function deleteRoom(roomId) {

    fetch(
        "http://localhost:8888/admin/rooms?id="
        + roomId,
        {
            method: "DELETE"
        }
    )
        .then(r => r.json())

        .then(data => {

            if (data.success) {

                alert("Deleted");

                location.reload();
            }
        });
}

function loadBookings() {

    fetch(
        "http://localhost:8888/admin/bookings"
    )
        .then(r => r.json())

        .then(data => {

            let container =
                document.getElementById(
                    "bookings"
                );

            container.innerHTML = "";

            data.forEach(booking => {

                container.innerHTML += `

                    <div class="room-card">

                        <h3>
                            Booking #${booking.id}
                        </h3>

                        <p>
                            User:
                            ${booking.userId}
                        </p>

                        <p>
                            Room:
                            ${booking.roomId}
                        </p>

                        <p>
                            From:
                            ${booking.startDate}
                        </p>

                        <p>
                            To:
                            ${booking.endDate}
                        </p>

                    </div>
                `;
            });
        });
}