
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Scanner;

class Book
{
    private int bookId;
    private String bookName;
    private String author;
    private String category;
    private int availablecopies;

    public Book (int bookId, String bookName, String author, String category, int availablecopies)
    {

        if (availablecopies < 0) {
            throw new IllegalArgumentException("Available Copies cannot be Zero ! ");
        }

        this.bookId=bookId;
        this.bookName=bookName;
        this.author=author;
        this.category=category;
        this.availablecopies=availablecopies;

    }

    public int getBookId()
    {
        return bookId;
    }

    public String getBookName()
    {
        return bookName;
    }

    public String getAuthor()
    {
        return author;
    }

    public String getCategory()
    {
        return category;
    }

    public int getAvailableCopies()
    {
        return availablecopies;
    }

    public void setBookName(String bookName)
    {
        this.bookName=bookName;
    }

    public void setAuthor(String author)
    {
        this.author=author;
    }

    public void setCategory(String category)
    {
        this.category=category;
    }

    public void setAvailableCopies(int availablecopies)
    {
        if(availablecopies < 0){
            throw new IllegalArgumentException("Available copies not be Zero .");
        }

        this.availablecopies=availablecopies;
    }

    public boolean isAvailable()
    {
        return availablecopies > 0 ;
    }
    public void decreaseCopies()
    {
        setAvailableCopies(availablecopies - 1);
    }

    public void increaseCopies()
    {
        setAvailableCopies(availablecopies + 1);
    }
    public void displayBookDetails()
    {
        System.out.println("BookId : " + bookId);
        System.out.println("BookName : " + bookName);
        System.out.println("Author : " + author);
        System.out.println("Category : " + category);
        System.out.println("AvailableCopies : " + availablecopies);
    }

}

class LibraryMember
{
    private int memberId;
    private String memberName;
    private String contactNumber;

    public LibraryMember(int memberId, String memberName, String contactNumber){
        this.memberId=memberId;
        this.memberName=memberName;
        this.contactNumber=contactNumber;
    }

    public int getMemberId()
        {
            return memberId;
        }

    public String getMemberName()
    {
        return memberName;
    }

    public String getContactNumber()
    {
        return contactNumber;
    }
    
    public void setMemberName(String memberName)
    {
        this.memberName=memberName;
    }

    public void setContactNumber(String contactNumber)
    {
        this.contactNumber=contactNumber;
    }
    public void displayMemberDetails()
    {
        System.out.println("MemberId : " + memberId);
        System.out.println("MemberName : " + memberName);
        System.out.println("ContactNumber : " + contactNumber);
    }
}

class Student extends LibraryMember
{
    private String department;
    private int year;

    public Student(int memberId , String MemberName , String ContactNumber , String department , int year)
    {
        super(memberId, MemberName, ContactNumber);
        this.department=department;
        this.year=year;
    }

    public String getDepartment()
    {
        return department;
    }

    public int getYear()
    {
        return year;
    }

    public void settDepartment(String department)
    {
        this.department=department;
    }

    public void setYear(int year)
    {
        this.year=year;
    }

    @Override 

    public void displayMemberDetails()
    {
        System.out.println("Member Type : Student");
        super.displayMemberDetails();
        System.out.println("Department : " + department);
        System.out.println("Year : " + year);
    }
}

class Faculty extends LibraryMember
{
    private String department;
    private String designation;
    
    public Faculty(int memberId, String memberName, String contactNumber, String department ,String designation)
    {
        super(memberId, memberName, contactNumber);
        this.department=department;
        this.designation=designation;
    }

    public String getDepartment()
    {
        return department;
    }

    public String getDesignation()
    {
        return designation;
    }

    public void setDepartment(String department)
    {
        this.department=department;
    }

    public void setDesignation(String designation)
    {
        this.designation=designation;
    }

    @Override 

    public void displayMemberDetails()
    {
        System.out.println("Member Type : Faculty");
        super.displayMemberDetails();
        System.out.println("Department : " + department);
        System.out.println("Designation : " + designation);

    }
}

class IssueRecord
{
    private int issueId;
    private int memberId;
    private int bookId;
    private String bookName;
    private LocalDate issueDate;
    private LocalDate returnDate;
    private boolean active;

    public IssueRecord(int issueId, int memberId , int bookId , String bookName)
    {
        this.issueId=issueId;
        this.memberId=memberId;
        this.bookId=bookId;
        this.bookName=bookName;
        this.issueDate = LocalDate.now();
        this.active = true;
    }

    public int getIssueId()
    {
        return issueId;
    }

    public int getMemberId()
    {
        return memberId;
    }

    public int getBookId()
    {
        return bookId;
    }

    public String getBookName()
    {
        return bookName;
    }

    public LocalDate getIssueDate()
    {
        return issueDate;
    }

    public LocalDate getreturnDate()
    {
        return returnDate;
    }

    public boolean getActive()
    {
        return active;
    }

    public boolean isActive()
    {
        return active;
    }

    public String getStatus()
    {
        return active ? "Issued" : "Returned" ;
    }

    public void markReturned()
    {
        this.active=false;
        this.returnDate=LocalDate.now();
    }

    public void displayRecord()
    {
        System.out.println("IssueId : " + issueId);
        System.out.println("MemberId : " + memberId);
        System.out.println("BookId " + bookId);
        System.out.println("BookName : " + bookName);
        System.out.println("Status : " + getStatus());
        System.out.println("IssueDate : " + issueDate);
        System.out.println("Returned Date : " + (returnDate == null ? "-" : returnDate.toString()));
    }
}

interface LibraryOperator
{
    void addBook(Book book);

    void displayBooks();

    void issueBook(int bookid , int memberid);

    void returnBook(int bookid , int memberid);
}

class Library implements LibraryOperator
{
    private ArrayList<Book> books = new ArrayList<>();
    private ArrayList<LibraryMember> members = new ArrayList<>();
    private HashMap<Integer, Book> bookMap = new HashMap<>();
    private LinkedHashMap<Integer, IssueRecord> issueRecords = new LinkedHashMap<>();
    private HashSet<Integer> issuedBookIds = new HashSet<>();

    private int nextMemberId = 1001;
    private int nextIssueId = 1;

    public boolean bookExists(int bookId)
    {
        return bookMap.containsKey(bookId);
    }

    @Override 

    public void addBook(Book book)
    {
        if(bookMap.containsKey(book.getBookId()))
        {
            System.out.println("Error: A book with ID " + book.getBookId() + " already exists!");
            return;
        }

        books.add(book);
        bookMap.put(book.getBookId(), book); 
        System.out.println("\nBook Added Successfully!");
    }

    private void printBookHeader()
    {
        System.out.println("ID");
        System.out.println("Book Name");
        System.out.println("Author");
        System.out.println("Category");
        System.out.println("Copies");

        System.out.println("-" . repeat(82));
    }
    @Override 

    public void displayBooks()
    {
        if(books.isEmpty())
        {
            System.out.println("No books available in the library.");
            return;
        }

        printBookHeader();
        for (Book b : books)
        {
            b.displayBookDetails();
        }

        System.out.println("Total number of books: " + books.size());

        System.out.println("\nBooks with zero available copies:");
        boolean found = false;

        for(Book b : books)
        {
            if (!b.isAvailable())
            {
                System.out.println("  " + b.getBookId() + " - " + b.getBookName());
                found = true;
            }
        }
        if(!found) 
            System.out.println("None");
    }


    public void searchBook(int bookId)
    {
        Book book = bookMap.get(bookId);
        if(book == null)
        {
            System.out.println("Book with ID " + bookId + " does not exist.");
            return;
        }
        System.out.println("\nBook Found!");
        System.out.println("Book ID : " + book.getBookId());
        System.out.println("Book Name : " + book.getBookName());
        System.out.println("Author : " + book.getAuthor());
        System.out.println("Category : " + book.getCategory());
        System.out.println("Available Copies : " + book.getAvailableCopies());
    } 

    public int generateMemberId()
    {
        int memberId = nextMemberId;
        nextMemberId++;
        return memberId;
    }


    public void registerMember(LibraryMember member)
    {
        if (findMember(member.getMemberId()) != null) {
            System.out.println("Error: A member with ID " + member.getMemberId() + " already exists!");
            return;
        }
        members.add(member);
         System.out.println("\nMember Registered Successfully! Member ID: " + member.getMemberId());
    }

    public LibraryMember findMember( int  memberId)
    {
        for(LibraryMember m : members)
        {
            if(m.getMemberId() == memberId)
                return m;
        }
        return null;
    }

    public void displayMembers()
    {
        if(members.isEmpty())
        {
            System.out.println("No Members Registered !");
            return;
        }

        for(LibraryMember m : members)
        {
            m.displayMemberDetails();
        }

        System.out.println("Total members: " + members.size());
    }


    public void searchMember(int memberId)
    {
        LibraryMember m = findMember(memberId);
        if (m == null) {
            System.out.println("Member with ID " + memberId + " not found.");
        } else {
            System.out.println("\nMember Found!");
            m.displayMemberDetails();
        } 
    }

    private IssueRecord findActiveRecord(int memberId, int bookId) {
        for (IssueRecord r : issueRecords.values()) {
            if (r.isActive() && r.getMemberId() == memberId && r.getBookId() == bookId) {
                return r;
            }
        }
        return null;
    }

     @Override
     
    public void issueBook(int bookId, int memberId) {
        LibraryMember member = findMember(memberId);
        if (member == null) {
            System.out.println("Error: Member with ID " + memberId + " does not exist.");
            return;
        }
        Book book = bookMap.get(bookId);
        if (book == null) {
            System.out.println("Error: Book with ID " + bookId + " does not exist.");
            return;
        }
        if (!book.isAvailable()) {
            System.out.println("Error: No copies of \"" + book.getBookName() + "\" are available.");
            return;
        }
        if (findActiveRecord(memberId, bookId) != null) {
            System.out.println("Error: This member has already issued this book.");
            return;
        }

        book.decreaseCopies();
        IssueRecord record = new IssueRecord(nextIssueId, memberId, bookId, book.getBookName());
        issueRecords.put(nextIssueId, record);
        nextIssueId++;
        issuedBookIds.add(bookId);

        System.out.println("\nBook Issued Successfully!\n");
        System.out.println("Member: " + member.getMemberName());
        System.out.println("Book: " + book.getBookName());
        System.out.println("Available Copies: " + book.getAvailableCopies());
    }

     @Override

    public void returnBook(int bookId, int memberId) {
        IssueRecord record = findActiveRecord(memberId, bookId);
        if (record == null) {
            System.out.println("Error: No active issue record found for this member and book.");
            return;
        }
        Book book = bookMap.get(bookId);
        record.markReturned();
        book.increaseCopies();

        boolean stillIssued = false;
        for (IssueRecord r : issueRecords.values()) {
            if (r.isActive() && r.getBookId() == bookId) {
                stillIssued = true;
                break;
            }
        }
        if (!stillIssued) issuedBookIds.remove(bookId);

        System.out.println("\nBook Returned Successfully!");
        System.out.println("Book: " + book.getBookName());
        System.out.println("Available Copies: " + book.getAvailableCopies());
    }

     public void displayIssuedBooks(boolean activeOnly) {
        boolean found = false;
        System.out.printf("%-9s %-10s %-8s %-28s %-10s %-12s %-12s%n",
                "IssueID", "MemberID", "BookID", "Book Name", "Status", "Issued On", "Returned On");
        System.out.println("-".repeat(95));
        for (IssueRecord r : issueRecords.values()) {
            if (activeOnly && !r.isActive()) continue;
            r.displayRecord();
            found = true;
        }
        if (!found) System.out.println("No records to display.");
    }

    private int countActiveRecords() {
        int count = 0;
        for (IssueRecord r : issueRecords.values()) {
            if (r.isActive()) count++;
        }
        return count;
    }

     public void generateReport() {
        int totalCopies = 0;
        for (Book b : books) totalCopies += b.getAvailableCopies();

        System.out.println("Library Report");
        System.out.println("Total books registered : " + books.size());
        System.out.println("Total registered members : " + members.size());
        System.out.println("Total active issue records : " + countActiveRecords());
        System.out.println("Total available book copies : " + totalCopies);
        System.out.println("Currently issued book IDs :" + issuedBookIds);
        System.out.println("Unavailable books (0 copies):");
        boolean found = false;
        for (Book b : books) {
            if (!b.isAvailable()) {
                System.out.println("  " + b.getBookId() + " - " + b.getBookName());
                found = true;
            }
        }
        if (!found) System.out.println("  None");
    }
}

public class D4MinorProject 
{
     private static Scanner sc = new Scanner(System.in);

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }

    private static String readString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            if (!line.isEmpty()) return line;
            System.out.println("Input cannot be empty.");
        }
    }

    private static void printMenu() {
        System.out.println("LIBRARY MANAGEMENT SYSTEM");
        System.out.println("1. Add Book");
        System.out.println("2. Display All Books");
        System.out.println("3. Search Book");
        System.out.println("4. Register Student");
        System.out.println("5. Register Faculty");
        System.out.println("6. Display All Members");
        System.out.println("7. Search Member");
        System.out.println("8. Issue Book");
        System.out.println("9. Return Book");
        System.out.println("10. Display Issued Books");
        System.out.println("11. Generate Library Report");
        System.out.println("12. Exit\n");
    }

    public static void main(String[] args) {
        Library library = new Library();
        boolean running = true;

        while (running) {
            printMenu();
            int choice = readInt("Enter Your Choice: ");

            switch (choice) {
                case 1: {
                    int id = readInt("Enter Book ID: ");
                    if (library.bookExists(id)) {
                        System.out.println("Error: A book with ID " + id + " already exists!");
                        break;
                    }
                    String name = readString("Enter Book Name: ");
                    String author = readString("Enter Author Name: ");
                    String category = readString("Enter Category: ");
                    int copies = readInt("Enter Available Copies: ");
                    if (copies < 0) {
                        System.out.println("Error: Copies cannot be negative.");
                        break;
                    }
                    library.addBook(new Book(id, name, author, category, copies));
                    break;
                }
                case 2:
                    library.displayBooks();
                    break;
                case 3:
                    library.searchBook(readInt("Enter Book ID: "));
                    break;
                case 4: {
                    String name = readString("Enter Student Name: ");
                    String contact = readString("Enter Contact Number: ");
                    String dept = readString("Enter Department: ");
                    int year = readInt("Enter Year: ");
                    LibraryMember m = new Student(library.generateMemberId(), name, contact, dept, year);
                    library.registerMember(m);
                    break;
                }
                case 5: {
                    String name = readString("Enter Faculty Name: ");
                    String contact = readString("Enter Contact Number: ");
                    String dept = readString("Enter Department: ");
                    String desig = readString("Enter Designation: ");
                    LibraryMember m = new Faculty(library.generateMemberId(), name, contact, dept, desig);
                    library.registerMember(m);
                    break;
                }
                case 6:
                    library.displayMembers();
                    break;
                case 7:
                    library.searchMember(readInt("Enter Member ID: "));
                    break;
                case 8: {
                    int memberId = readInt("Enter Member ID: ");
                    int bookId = readInt("Enter Book ID: ");
                    library.issueBook(bookId, memberId);
                    break;
                }
                case 9: {
                    int memberId = readInt("Enter Member ID: ");
                    int bookId = readInt("Enter Book ID: ");
                    library.returnBook(bookId, memberId);
                    break;
                }
                case 10: {
                    String ans = readString("Show only active records? (y/n): ");
                    library.displayIssuedBooks(ans.equalsIgnoreCase("y"));
                    break;
                }
                case 11:
                    library.generateReport();
                    break;
                case 12:
                    System.out.println("Thank you for using the Library Management System. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please select 1-12.");
            }
        }
    }    
}
