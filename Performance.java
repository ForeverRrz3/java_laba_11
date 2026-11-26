public class Performance {
    private int day;
    private int month;
    private int year;
    private String time;
    private String title;

    public Performance(int day, int month, int year, String time, String title) {
        this.day = day;
        this.month = month;
        this.year = year;
        this.time = time;
        this.title = title;
    }

    public int getDay() {
        return day;
    }

    public int getMonth() {
        return month;
    }

    public int getYear() {
        return year;
    }

    public String getTitle() {
        return title;
    }

    public String toString() {
        return day + " " + month + " " + year + " " + time + " " + title;
    }
}
