package it.polimi.ingsw.nemesi.spot;

import java.io.Serializable;

public class Worker extends Decorator implements Serializable {
	/**
	 * This is the id of the class worker
	 */
	private final int id = -1;

	/**
	 * This is the owner of the worker
	 */
	private final String userID;

	/**
	 * This is the color of the worker
	 */
	private final int color;

	/**
	 * This is the if of the worker (1 or 2)
	 */
	private final int workerID;

	/**
	 * This is the constructor of the class
	 * @param decoratedSpot is the spot to decorate with this class
	 * @param userID is the username of the owner of the worker
	 * @param color is the color of the worker
	 * @param workerID is the id of the worker
	 */
	public Worker(Spot decoratedSpot, String userID, int color, int workerID) {
		super(decoratedSpot);
		this.userID = userID;
		this.color = color;
		this.workerID = workerID;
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
	 * @return the owner of the worker
	 */
	@Override
	public String getOwner() {
		return userID;
	}

	/**
	 * @return the color of the worker
	 */
	@Override
	public int getColor(){
		return color;
	}

	/**
	 * @return the ID of the worker
	 */
	public int getWorkerID(){
		return workerID;
	}
}
