import java.util.UUID;

public class Player {
    private UUID id;
    private String name;
    private int jerseyNumber;

    Player(String name, int jerseyNumber) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.jerseyNumber = jerseyNumber;
    }    

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getJerseyNumber() {
        return jerseyNumber;
    }

    public void setJerseyNumber(int jerseyNumber) {
        this.jerseyNumber = jerseyNumber;
    }

    public boolean equals(Object obj) {
        if (obj == null) return false;

        if (obj.getClass() != this.getClass()) return false;
        
        final Player other = (Player) obj;

        return other.getId().equals(this.getId());
    }
}