package it.polimi.ingsw.nemesi.spot;

import java.io.Serializable;

public abstract class Decorator implements Spot, Serializable {
	/**
	 * This is the sport decorated by another one
	 */
	protected Spot decoratedSpot;

	/**
	 * This is the constructor of the class
	 * @param decoratedSpot is the spot to decorate whit another one
	 */
	public Decorator(Spot decoratedSpot){
		this.decoratedSpot = decoratedSpot;
	}
}
