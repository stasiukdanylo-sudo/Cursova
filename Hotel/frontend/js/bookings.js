let userId =
    localStorage.getItem(
        "userId"
    );

if (!userId) {

    location.href =
        "login.html";
}

loadBookings();

function loadBookings() {

    fetch(
        "http://localhost:8888/book?userId="
        + userId
    )
        .then(r => r.json())

        .then(data => {

            let container =
                document.getElementById(
                    "bookings"
                );

            container.innerHTML = "";

            if (data.length === 0) {

                container.innerHTML = `

                    <div class="room-card">

                        <h2>
                            No bookings yet
                        </h2>

                    </div>
                `;

                return;
            }

            data.forEach(booking => {

                container.innerHTML += `

                    <div class="room-card">

                        <h2>
                            Booking #${booking.id}
                        </h2>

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

                        <button
                            onclick="cancelBooking(${booking.id})"
                        >

                            Cancel booking

                        </button>

                    </div>
                `;
            });
        });
}

function cancelBooking(bookingId) {

    fetch(
        "http://localhost:8888/book?id="
        + bookingId,
        {
            method: "DELETE"
        }
    )
        .then(r => r.json())

        .then(data => {

            if (data.success) {

                alert(
                    "Booking cancelled"
                );

                loadBookings();

            } else {

                alert(
                    "Error"
                );
            }
        });
}