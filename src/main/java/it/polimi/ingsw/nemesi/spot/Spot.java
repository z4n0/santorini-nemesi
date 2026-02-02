package it.polimi.ingsw.nemesi.spot;

public interface Spot {

   /**
    * @return the decorated spot, the class that has been decorated with this one
    */
   Spot getUnder();

   /**
    * @return the id of the class
    */
   int getId();

   /**
    * @return the owner of the worker, otherwise null
    */
   String getOwner();

   /**
    * @return the color of the worker, otherwise null
    */
   int getColor();
}
