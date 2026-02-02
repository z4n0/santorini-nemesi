package it.polimi.ingsw.nemesi.spot;

import java.io.Serializable;

public class Ground implements Spot, Serializable {
	/**
	 * This is the id of the ground
	 */
	private final int id = 0;

	/**
	 * @return null because this is the base block, so he hasn't blocks under
	 */
	@Override
	public Spot getUnder(){
		return null;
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
