package comp2402a3;
import java.lang.reflect.Array;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Random;
import java.lang.StringBuilder;


/**
 * Implements the List interface as a skiplist so that all the
 * standard operations take O(log n) time.
 * 
 * This is a modified version that only stores characters, with a few
 * added methods specific to Assignment 3 of COMP2402.
 *  
 * @author morin
 * modified by Darryl Hill
 *
 */
public class CharSkiplist extends AbstractList<Character> {

	/**
	 * The Node class used in CharSkiplist.
	 */
	protected static class Node {
		char x;
		Node[] next;
		int[] length;
		@SuppressWarnings("unchecked")
		public Node(char ix, int h) {
			x = ix;
			next = (Node[])Array.newInstance(Node.class, h+1);
			length = new int[h+1];
		}
		public int height() {
			return next.length - 1;
		}
	}

	/**
	 * This node sits on the left side of the skiplist
	 */
	protected Node sentinel;
	
	/**
	 * The maximum height of any element
	 */
	int h;
	
	/**
	 * The number of elements stored in the skiplist
	 */
	int n;
	
	/**
	 * A source of random numbers
	 */
	Random rand;
	
	public CharSkiplist() {
		n = 0;
		sentinel = new Node('S', 32);
		h = 0;
		// This will give you a different Skiplist each time you run
		// your code
		rand = new Random(System.currentTimeMillis());

		// This will give you the same Skiplist each time you run on the
		// same input. Can be useful for debugging.

//		rand = new Random(2);
	}
	
	/**
	 * Find the node that precedes list index i in the skiplist.
	 * 
	 * @return the predecessor of the node at index i or the final
	 * node if i exceeds size() - 1.
	 */
	protected Node findPred(int i) {
		Node u = sentinel;
		int r = h;
		int j = -1;   // index of the current node in list 0
		while (r >= 0) {
			while (u.next[r] != null && j + u.length[r] < i) {
				j += u.length[r];
				u = u.next[r];
			}
			r--;
		}
		return u;
	}

	/**
	 * Find the node that precedes list index i in the skiplist.
	 * Currently this is exactly the same as findPred. You should
	 * modify it to store the path that was followed. 
	 * 
	 * This will be called just before toStringWithPath is called.
	 * The path you follow here should be indicated in toStringWithPath.
	 * 
	 * @return the predecessor of the node at index i or the final
	 * node if i exceeds size() - 1.
	 */
	protected Node findPredPath(int i) {
		// TODO store the path somehow
		if (i < 0 || i > n) throw new IndexOutOfBoundsException();
		Node u = sentinel;
		int r = h;
		int j = -1;   // index of the current node in list 0
		while (r >= 0) {
			while (u.next[r] != null && j + u.length[r] < i) {
				j += u.length[r];
				u = u.next[r];
			}
			r--;
		}
		return u;
	}

	public Character get(int i) {
		if (i < 0 || i > n-1) throw new IndexOutOfBoundsException();
		return findPred(i).next[0].x;
	}

	public Character set(int i, Character x) {
		if (i < 0 || i > n-1) throw new IndexOutOfBoundsException();
		Node u = findPred(i).next[0];
		char y = u.x;
		u.x = x;
		return y;
	}

	/**
	 * Insert a new node into the skiplist
	 * @param i the index of the new node
	 * @param w the node to insert
	 * @return the node u that precedes v in the skiplist
	 */
	protected Node add(int i, Node w) {
		Node u = sentinel;
		int k = w.height();
		int r = h;
		int j = -1; // index of u
		while (r >= 0) {
			while (u.next[r] != null && j+u.length[r] < i) {
				j += u.length[r];
				u = u.next[r];
			}
			u.length[r]++; // accounts for new node in list 0
			if (r <= k) {
				w.next[r] = u.next[r];
				u.next[r] = w;
				w.length[r] = u.length[r] - (i - j);
				u.length[r] = i - j;
			}
			r--;
		}
		n++;
		return u;
	}

	/**
	 * Simulate repeatedly tossing a coin until it comes up tails.
	 * Note, this code will never generate a height greater than 32
	 * @return the number of coin tosses - 1
	 */
	protected int pickHeight() {
		int z = rand.nextInt();
		int k = 0;
		int m = 1;
		while ((z & m) != 0) {
			k++;
			m <<= 1;
		}
		return k;
	}

	public void add(char x){
		add(size(), x);
	}
	
	public void add(int i, Character x) {
		if (i < 0 || i > n) throw new IndexOutOfBoundsException();
		Node w = new Node(x, pickHeight());
		if (w.height() > h) 
			h = w.height();
		add(i, w);
	}
	
	public Character remove(int i) {
		if (i < 0 || i > n-1) throw new IndexOutOfBoundsException();
		char x = sentinel.x;
		Node u = sentinel;
		int r = h;
		int j = -1; // index of node u
		while (r >= 0) {
			while (u.next[r] != null && j+u.length[r] < i) {
				j += u.length[r];
				u = u.next[r];
			}
			u.length[r]--;  // for the node we are removing
			if (j + u.length[r] + 1 == i && u.next[r] != null) {
				x = u.next[r].x;
				u.length[r] += u.next[r].length[r];
				u.next[r] = u.next[r].next[r];
				if (u == sentinel && u.next[r] == null)
					h--;
			}
			r--;
		}
		n--;
		return x;
	}

	public void clear() {
		n = 0;
		h = 0;
		Arrays.fill(sentinel.length, 0);
		Arrays.fill(sentinel.next, null);
	}

	public boolean isEmpty() {
		return n == 0;
	}

	public Iterator<Character> iterator() {
		class SkiplistIterator implements Iterator<Character> {
			Node u;
			int i;
			boolean removable;
			public SkiplistIterator() {
				u = sentinel;
				i = -1;
				removable = false;
			}
			public boolean hasNext() {
				return u.next[0] != null;
			}
			public Character next() {
				if (u.next[0] == null)
					throw new NoSuchElementException();
				u = u.next[0];
				i++;
				removable = true;
				return u.x;
			}
			public void remove() {
				if (!removable)
					throw new IllegalStateException();
				CharSkiplist.this.remove(i);
				i--;
				removable = false;
			}
		}
		return new SkiplistIterator();
	}

	/**
	 * This is a destructive append. That is, 
	 * 'this' will contain all the nodes from 'list', 
	 * and after the appendSkiplist method returns, list
	 * will be empty. Should run in O(log n) time. 
	 * @param list
	 */
	public void appendSkiplist(CharSkiplist list){
		// TODO complete this method
		
	}

	/**
	 * This should split 'this' CharSkiplist at index i. 
	 * All Nodes from index i onwards should be returned 
	 * in a new CharSkiplist in the same order as they 
	 * were in previously.
	 * 
	 * All data elements from i onwards should be removed 
	 * from 'this' CharSkiplist.
	 * 
	 * Should run in O(log n) expected time. 
	 * @return A new CharSkiplist containing all the elements 
	 * from index i onwards.
	 */
	public CharSkiplist splitList(int i){
		if(i<0||i>n-1) throw new IndexOutOfBoundsException();
		//TODO complete this method.
		return null;
	}
	
	
	/**
	 * Output the current CharSkiplist to a String in a way
	 * that shows the Node structure of the CharSkiplist.
	 * @return a String with the CharSkiplist nicely formatted.
	 */
	public String toStringWithNodes(){
		// this little routine is just for printing it out in a readable way		
		StringBuilder str = new StringBuilder();

		for (int currentHeight = h; currentHeight >= 0; currentHeight--) {

			// a node reference for tracking the node we are currently printing
			Node currentList = sentinel;

			// a node reference (list L_0 only) for aligning everything during printing
			Node bottomList = sentinel;

			str.append("[ sentinel ] ---> ");

			while (currentList.next[currentHeight] != null) {
				currentList = currentList.next[currentHeight];
				bottomList = bottomList.next[0];

				while (currentList.x != bottomList.x) {
					str.append("-------> ");
					bottomList = bottomList.next[0];
				}
				str.append("[ " + currentList.x + " ] -> ");
			}
			str.append("\n");
			
		}
		//print out the indices
		Node currentList = sentinel;
		str.append("                  ");
		for (int i = 0; i < n; i++){
			currentList = currentList.next[0];
			if (i < 10)
				str.append("  " + i + "      ");
			else
				str.append("  " + i + "     ");
		}
		str.append("\n");

		return str.toString();

	}

	/**
	 * Currently identical to 'toStringWithNodes'. You should 
	 * modify it so that it highlights the path taken in the 
	 * last call to findPredPath(int i). To highlight a path
	 * replace all instances of 
	 * 
	 * ->, --->, or -------> 
	 * 
	 * with
	 * 
	 * >>, >>>>, or >>>>>>>> 
	 * 
	 * along the path. You do NOT have to indicate downward steps. 
	 * This method should work ONCE per call to findPredPath().
	 * If you call it twice in a row without a second call to 
	 * findPredPath(), it does not need to highlight
	 * the path on the second call (although it can if you like).
	 * 
	 * @return A String with the Node structure and the last search
	 * path highlighted.
	 */
	public String toStringWithPath(){
		//TODO highlight the path as per the instructions above. 
		StringBuilder str = new StringBuilder();

		for (int currentHeight = h; currentHeight >= 0; currentHeight--) {

			// a node reference for tracking the node we are currently printing
			Node currentList = sentinel;

			// a node reference (list L_0 only) for aligning everything during printing
			Node bottomList = sentinel;

			str.append("[ sentinel ] ---> ");

			while (currentList.next[currentHeight] != null) {
				currentList = currentList.next[currentHeight];
				bottomList = bottomList.next[0];

				while (currentList.x != bottomList.x) {
					str.append("-------> ");
					bottomList = bottomList.next[0];
				}
				str.append("[ " + currentList.x + " ] -> ");
			}
			str.append("\n");
		}

		//print out the indices
		Node currentList = sentinel;
		str.append("                  ");
		for (int i = 0; i < n; i++){
			currentList = currentList.next[0];
			if (i < 10)
				str.append("  " + i + "      ");
			else
				str.append("  " + i + "     ");
		}
		str.append("\n");

		return str.toString();

	}

	public int size(){
		return n;
	}
	
	
	/**
	 * Similar to toStringWithNodes, except that this method
	 * also includes the length of each next pointer in the
	 * returned String. To be used for debugging. 
	 * @return A String of the Node structure and the length
	 * of each next pointer. 
	 */
	public String toStringWithLength(){
		StringBuilder str = new StringBuilder();
		// this little routine is just for printing it out in a readable way
		for (int currentHeight = h; currentHeight >= 0; currentHeight--) {
			//get all Nodes at this height


			// a node reference for tracking the node we are currently printing
			Node currentList = sentinel;

			// a node reference (list L_0 only) for aligning everything during printing
			Node bottomList = sentinel;

			// the first and last nodes on the path at this height

			str.append("[ sentinel ] ---> ");

			while (currentList.next[currentHeight] != null) {
				Node oldNode = currentList;
				currentList = currentList.next[currentHeight]; // this is the target
				bottomList = bottomList.next[0];

				while (bottomList.x != currentList.x) {

					// if there are 2 digits make space for them
					if (oldNode.length[currentHeight]>9){
						str.append("--").append(oldNode.length[currentHeight]).append("---> ");
					}else{
						str.append("--").append(oldNode.length[currentHeight]).append("----> ");
					}
					bottomList = bottomList.next[0];
				}
				str.append("[ " + currentList.x + " ] -> ");
			}
			str.append("\n");
		}

		//print out the indices
		Node currentList = sentinel;
		str.append("                  ");
		for (int i = 0; i < n; i++){
			currentList = currentList.next[0];
			if (i < 10)
				str.append("  " + i + "      ");
			else
				str.append("  " + i + "     ");
		}
		str.append("\n");
		return str.toString();

	}
	
	public static void main(String[] args) {
		CharSkiplist mySkiplist = new CharSkiplist();
		
		for (int i = 0; i < (int)('g'-'a') ; i++){
			mySkiplist.add(0,(char)('a'+i));
		}

		System.out.println("toStringWithNodes():\n");
		System.out.println(mySkiplist.toStringWithNodes());
		System.out.println("\ntoStringWithLength():\n");
		System.out.println(mySkiplist.toStringWithLength());


		mySkiplist.findPredPath(4);
		// This call should highlight the path taken in the
		// call above.
		System.out.println("\ntoStringWithPath() on a call to findPredPath(4):\n");
		System.out.println(mySkiplist.toStringWithPath());
	
	}

}
