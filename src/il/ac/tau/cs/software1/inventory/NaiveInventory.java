package il.ac.tau.cs.software1.inventory;

/*
 * A simple array-based Inventory (Question 6).
 */
public class NaiveInventory implements Inventory {

	private static final int INITIAL_CAPACITY = 100;
	private Collectible[] array;
	private int counter;
	// TODO: add the fields:
	//       - an array of Collectibles (it may be larger than the number of items actually stored)
	//       - an int that counts how many items are actually stored

	public NaiveInventory() {
		this.array=new Collectible[INITIAL_CAPACITY];
		this.counter=0;
	}

	@Override
	public void collect(Collectible collectible) {
			if (this.counter==this.array.length)
			{
			Collectible[] temparr=new Collectible[(this.array.length)*2];
			for (int i=0;i<this.array.length;i++)
			{
				temparr[i]=this.array[i];
			}
			this.array=temparr;
			}
			this.array[counter]=collectible;
			this.counter++;

	}

	@Override
	public float getTotalWeight() {
		float sum=0;
		for (int i=0;i<counter;i++)
		{
			sum+=this.array[i].getWeight();
		}
		return sum;
	}

	@Override
	public int getCurrentCount() {
		return this.counter;
	}

	// Returns the array of Collectibles that is stored in the field of this class
	public Collectible[] getCollArr() {
		return this.array;
	}
}
