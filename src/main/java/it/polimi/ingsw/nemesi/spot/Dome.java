package it.polimi.ingsw.nemesi.spot;

import java.io.Serializable;

public class Dome extends Decorator implements Serializable {
	/**
	 * This is the id of the dome
	 */
	private final int id = 4;

	/**
	 * This is the constructor of the class
	 * @param decoratedSpot is the spot to decorate with this class
	 */
	public Dome(Spot decoratedSpot){
		super(decoratedSpot);
	}

	/**
	 * @return the decorated spot, the class that has been decorated with this one
	 */
	@Override
	public Spot getUnder(){
		return this.decoratedSpot;
	}

	/**
	 * @return the id of the class
	 */
	@Override
	public int getId() {
		return id;
	}

	/**
	 * @return null because the block hasn't an owner
	 */
	@Override
	public String getOwner() {
		return null;
	}

	/**
	 * @return 0 because the block hasn't a color
	 */
	@Override
	public int getColor() {
		return 0;
	}
}
