package extended.ui.myfoodapp.data;

public class Booking {
    public long id;
    public String name;
    public String phone;
    public String email;
    public String roomType;
    public String service;
    public String checkIn;   // yyyy-MM-dd
    public String checkOut;  // yyyy-MM-dd
    public int guests;
    public int roomPrice;
    public int servicePrice;
    public String createdAt;


    public String notes;

    public Booking() {}

    public Booking(String name, String phone, String email, String roomType, String service,
                   String checkIn, String checkOut, int guests, String notes) {
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.roomType = roomType;
        this.service = service;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.guests = guests;
        this.notes = notes;
    }
}
