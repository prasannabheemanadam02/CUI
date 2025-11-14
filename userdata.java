package java_project;


	import java.io.DataOutputStream;
	import java.io.FileOutputStream;


	public class userdata {

		public static void main(String[] args) {
			try (FileOutputStream fos = new FileOutputStream("userdata.txt");
		             DataOutputStream dos = new DataOutputStream(fos)) {

		            // Example: Adding data for 3 cards
		            String[] usernames = {"prasanna", "Priya", "aakash"};
		            long[] accountNums = {625625722L, 725625823L, 825625924L};
		            long[] cardNums = {454534536L, 554534537L, 654534538L};
		            int[] atmPins = {7258, 8321, 9472};
		            long[] amounts = {10000L, 15000L, 12000L};

		            for (int i = 0; i < usernames.length; i++) {
		                dos.writeUTF(usernames[i]);
		                dos.writeLong(accountNums[i]);
		                dos.writeLong(cardNums[i]);
		                dos.writeInt(atmPins[i]);
		                dos.writeLong(amounts[i]);
		            }
		            System.out.println("User information for multiple cards saved successfully.");
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }
	}
	
	



