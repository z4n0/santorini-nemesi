package it.polimi.ingsw.nemesi.turn;

import it.polimi.ingsw.nemesi.limitations.Limitation;

import java.util.ArrayList;

public class Turn {
    /**
     * This is the id of the turn
     */
    private final int id;

    /**
     * This is the owner of the turn
     */
    private String owner;

    /**
     * This is the list of limitations imposed to the player in the turn
     */
    private ArrayList<Limitation> limitations;

    /**
     * This is the list of phases
     */
    private ArrayList<Phase> phases;

    /**
     * True if the turn could finish
     */
    private boolean endTurn;

    /**
     * This is the constructor of the class
     * @param id is the id of the turn
     */
    public Turn(int id) {
        this.id = id;
        this.owner=null;
        this.phases=new ArrayList<Phase>();
        this.limitations = new ArrayList<Limitation>();
        this.endTurn = false;
    }

    /**
     * @return the id of the turn
     */
    public int getId() {
        return id;
    }

    /**
     * Add a limitation to the list of limitations
     * @param limitation is the limitation to check
     */
    public void addLimitation(Limitation limitation) {
        limitations.add(limitation);
    }

    /**
     * @return the list of phases
     */
    public ArrayList<Phase> getPhases() {
        return phases;
    }

    /**
     * Add a phase to the list of phases
     * @param phase is the phase to add to the list
     */
    public void addPhase(Phase phase){
        phases.add(phase);
    }

    /**
     * @return the owner of the turn
     */
    public String getOwner() {
        return owner;
    }

    /**
     * Set the owner of the turn
     * @param owner is the username to set
     */
    public void setOwner(String owner) {
        this.owner = owner;
    }

    /**
     * Setter of the end of the turn
     * @param end is the value to set
     */
    public void setEndTurn(boolean end){
        this.endTurn = end;
    }

    /**
     * @return the variable endTurn
     */
    public boolean isEndTurn() {
        return endTurn;
    }

    /**
     * @return the list of limitations
     */
    public ArrayList<Limitation> getLimitations(){
        return limitations;
    }
}