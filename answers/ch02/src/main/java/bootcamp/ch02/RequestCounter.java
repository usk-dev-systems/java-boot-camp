package bootcamp.ch02;

public class RequestCounter {

    public static int countRequiringApproval(Request[] requests) {
        int count = 0;
        for (int i = 0; i < requests.length; i++) {
            // 経費か休暇かを気にせず、同じ呼び方で判定できるのが interface の利点
            if (requests[i].requiresManagerApproval()) {
                count++;
            }
        }
        return count;
    }
}
