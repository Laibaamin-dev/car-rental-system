# Obsidian Rentals - Car Rental System (complete)

Java Swing desktop application, Maven project for Apache NetBeans.

## Open it in NetBeans
1. Unzip this file.
2. In NetBeans choose **File > Open Project**, select the unzipped `scd_project` folder
   (it shows a Maven icon because it contains `pom.xml`) and click **Open Project**.
3. Wait for the dependency download the first time (internet needed, JUnit only).
4. Press **F6** to run. Sign in with **admin / admin123**.

If NetBeans reports a Java version problem, open `pom.xml` and set `maven.compiler.source` and
`maven.compiler.target` to your JDK version (8, 11 or 17; not higher than your JDK).

## Run the unit tests
Right-click the project > **Test** (Alt+F6). Result: 121 tests, 0 failures.
The last run is in `docs/test-results.txt`. The line "Could not read ... invalid stream header"
in it is expected: one test damages the data file on purpose to check the fallback.

## What is implemented (100 %)
| # | Work package                                         | Weight |
|---|------------------------------------------------------|--------|
| 1 | GUI: theme, login, 7 screens, dialogs, car photo     | 20 %   |
| 2 | Data layer: models and file storage                  | 8 %    |
| 3 | Login and sign-out                                   | 4 %    |
| 4 | Vehicles module                                      | 9 %    |
| 5 | Customers module                                     | 9 %    |
| 6 | Bookings module                                      | 16 %   |
| 7 | Returns module (late fee 1.5x daily rate per day)    | 12 %   |
| 8 | Dashboard and reports (statistics, revenue, CSV)     | 16 %   |
| 9 | Unit tests (121) and documentation                   | 6 %    |

## Unit tests
| Test class          | Tests | Covers |
|---------------------|-------|--------|
| AuthenticationTest  | 6     | login rules |
| VehicleServiceTest  | 25    | add, edit, delete, validation, maintenance |
| CustomerServiceTest | 14    | add, edit, delete, validation, rental count |
| BookingServiceTest  | 29    | price, availability, dates, cancel, overdue status |
| ReturnServiceTest   | 15    | late fee, early return, freeing the car, rejected returns |
| ReportServiceTest   | 13    | dashboard statistics, revenue grouping, CSV export |
| PersistenceTest     | 9     | data survives restart, damaged file fallback |
| ModelTest           | 10    | model classes |

## Replace the car photo
`src/main/resources/carrental/ui/car.png` is a transparent PNG of the car (side view).
Replace it with another transparent PNG of the same name to show a different car on the login
screen and the dashboard.

## Build the Windows exe automatically (GitHub Actions)
`.github/workflows/build-exe.yml` tests the project and builds `ObsidianRentals.exe` on every push.
Push the project to GitHub, open the **Actions** tab, and download the artifact
`ObsidianRentals-windows` (portable zip and installer).

## Structure
- `src/main/java/carrental/model`    Car, Customer, Booking
- `src/main/java/carrental/service`  RentalService (business rules), DataStore (file storage)
- `src/main/java/carrental/ui`       Theme, Ui, LoginFrame, MainFrame and one panel per screen
- `src/test/java/carrental`          JUnit tests
Data is saved in `carrental-data.dat` in the folder the program runs from. Delete it to restore the sample data.
