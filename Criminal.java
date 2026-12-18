public class Criminal {
    private int id;
    private String name;
    private String crime;
    private String status; 

    public Criminal(int id, String name, String crime, String status) {
        this.id = id;
        this.name = name;
        this.crime = crime;
        this.status = status;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCrime() { return crime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return id + "," + name + "," + crime + "," + status;
    }

    public static Criminal fromString(String line) {
        String[] parts = line.split(",");
        return new Criminal(
            Integer.parseInt(parts[0].trim()),
            parts[1].trim(),
            parts[2].trim(),
            parts[3].trim()
        );
    }
}
