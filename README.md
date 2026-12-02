# V-Track: Vehicle Reservation and Management System

# 1. Project Title

V-Track: Vehicle Reservation and Management System

# 2. Project Description

V-Track is a web-based vehicle reservation and management system designed to make vehicle booking and fleet management more organized and convenient. It allows users to browse available vehicles, make reservations, and manage their booking information. It also provides administrative functions for managing vehicle records and monitoring reservations.

# 3. Problem Being Addressed

Managing vehicle reservations manually can be time-consuming and may lead to problems such as scheduling conflicts, difficulty tracking vehicle availability, and disorganized reservation records.

V-Track aims to address these problems by providing a centralized system where users can view vehicles and make reservations while administrators can manage vehicle information and reservation records.

# 4. Project Objectives

The main objectives of V-Track are:

- To provide an organized platform for browsing available vehicles.
- To allow users to make and manage vehicle reservations.
- To help administrators manage vehicle information and reservation records.
- To make the reservation process more convenient and accessible.
- To reduce the difficulties associated with manual vehicle reservation management.

# 5. Target Users

The system is intended for:

- **Customers/Users:** Individuals who want to browse vehicles and make reservations.
- **Administrators:** Authorized users responsible for managing vehicle information and monitoring reservations.

# 6. Main Features

V-Track includes the following features:
**Customer Features**
- Customer Registration – Creates a rider account using a name, date of birth, contact number, and password.
- Customer Login – Allows registered users to sign in.
- Age Validation – Checks that a registering rider is at least 18 years old.
- Vehicle Catalog – Displays vehicle photos, names, categories, seating capacity, daily rates, and availability.
- Search and Filters – Allows users to search vehicles and filter by category or seating capacity.
- Sorting Options – Sorts vehicles by fleet order, vehicle name, or daily price.
- Card and Table Views – Provides two ways to view the vehicle fleet.
- Vehicle Reservation – Allows customers to select a vehicle and enter rental dates.
- Quick Date Selection – Provides 1-day, 3-day, and 7-day date presets in the booking dialog.
- Booking History – Displays the current user's reservation records and statuses.
- Booking Cancellation – Allows eligible Pending or Approved reservations to be cancelled.
- Authorization Paper – Allows users to view and print reservation information.
**Administrator Features**
- Admin Login – Provides a separate login option for authorized fleet administrators.
- Admin Dashboard – Displays customer bookings and fleet information.
- Reservation Management – Allows administrators to approve, reject, and mark bookings as completed/returned.
- Vehicle Management – Allows administrators to add, edit, and delete vehicle records.
- Fleet Status Monitoring – Displays whether vehicles are available, reserved, in use, or under maintenance.
- Booking and Fleet Tables – Presents reservation and vehicle information in organized tables.
**Interface Features**
- Animated Splash Screen – Displays an animated V-Track introduction when the application starts.
- Custom Swing Components – Uses rounded panels, styled buttons, and status indicators.
- Vehicle Images – Loads vehicle photos from external image links and uses category-based fallback images when needed.

# 7. Technologies Used

| Technology | Library	Purpose |
|---|---|
| Java |	Main programming language used to develop the application. |
| Java Swing |	Builds the desktop graphical user interface, windows, dialogs, buttons, tables, and other components. |
| Java AWT |	Supports layouts, graphics, colors, fonts, and mouse interactions. |
| Java Time API |	Handles dates, rental periods, and age validation. |
| Java Collections Framework |	Stores and manages users, vehicles, and reservations during runtime. |
| Java Streams and Lambda Expressions |	Supports filtering, searching, sorting, and event handling. |
| SwingWorker | Loads vehicle images in the background to help keep the interface responsive. |
| Unsplash image URLs |	Supplies vehicle images displayed in the vehicle catalog. |

## 8. Team Members and Roles

| Team Member | Assigned Role |
|---|---|
| Pabunan, Railey Luis T. | Project Manager/Fullstack Developer |
| Astillo, Jancelle | Frontend Developer |
| Pullan, Anton Luise | Frontend Developer |
| Alo, Dondon | Backend Developer |


# 9. OOP Concepts Demonstrated

V-Track is implemented in Java and organizes its interface, data, and operations using classes and objects. The code demonstrates the four fundamental OOP principles as follows:
**Encapsulation**
Encapsulation is demonstrated by keeping interface state and implementation details inside their respective classes. For example, Main and AuthPanel use private fields and private helper methods to manage their internal operations. Related user, vehicle, and reservation information is also grouped into model classes in SystemData.
**Inheritance**
Inheritance is demonstrated when custom V-Track classes extend existing Java Swing classes. Examples include:
- Main extends JFrame
- RoundedPanel extends JPanel
- ModernButton extends JButton
- SplashPanel extends JPanel
- AuthPanel extends JPanel
- StatusBadgeRenderer extends DefaultTableCellRenderer
These classes reuse the properties and functionality of their parent classes while adding V-Track-specific behavior and appearance.
**Polymorphism**
Polymorphism is demonstrated through method overriding. V-Track customizes inherited behavior by providing its own implementations of methods such as:
- paintComponent(Graphics g) in RoundedPanel, ModernButton, and SplashPanel.
- getTableCellRendererComponent(...) in StatusBadgeRenderer.
- doInBackground() and done() in the anonymous SwingWorker implementation used to load vehicle images.
The @Override annotations in the code identify these overridden methods.
**Abstraction**
Abstraction is demonstrated through the use of an interface and helper methods that expose necessary operations while keeping implementation details inside the relevant classes.

For example:
- SimpleDocumentListener is an interface that extends Java's DocumentListener and provides default implementations for document-change events.
- Methods such as openBookingDialog(), openVehicleDialog(), and openReceiptDialog() provide a clear operation for opening the corresponding dialog without requiring the calling code to manage every UI construction detail.
- Methods such as getVehicleStatus() provide a simple result while handling the status-checking logic internally.
These implementations allow the rest of the application to use functionality through defined methods and interfaces.

# 10. Instructions for Running the Program
Keep the following three Java source files in the same project folder:
V-Track/
│
├── Main.java
├── AuthAndDialogs.java
├── SystemData.java
└── README.md
File Descriptions:
- Main.java – Contains the main application window, navigation tabs, vehicle catalog, reservation views, admin dashboard, and application startup method.
- AuthAndDialogs.java – Contains authentication screens, custom Swing components, booking and vehicle dialogs, receipt/authorization paper dialogs, and reusable interface helpers.
- SystemData.java – Contains the User, Vehicle, and Reservation data model classes, application data collections, sample records, age validation, and vehicle-status logic.
- README.md – Provides project information, features, setup instructions, and documentation.
  
# 11. Known Limitations

- The system currently operates as a browser-based application.
- System information is stored locally in the browser rather than in a centralized online database.
- Data stored in browser Local Storage is limited to the browser and device being used.
- The current authentication implementation uses client-side JavaScript and is not suitable for secure production authentication.
- The system requires an internet connection for externally hosted interface resources.

# 12. Future Improvements

Possible improvements for future versions include:

- Implementing a centralized database for storing vehicle and reservation records.
- Adding stronger authentication and account security.
- Developing a responsive mobile version.
- Adding online payment integration.
- Adding email or SMS reservation notifications.
- Improving administrative reporting and reservation monitoring.

## 13. Project Contributors

**Developed by:**  
KANEN BUSENG

**Team Members:**
- Alo, Dondon
- Astillo, Jancelle
- Pabunan, Railey Luis
- Pullan, Anton Luise

**Project:** V-Track – Vehicle Reservation and Management System

**Course/Subject:** Object Oriented Programming - 101

**Academic Year:** 2026-2027
