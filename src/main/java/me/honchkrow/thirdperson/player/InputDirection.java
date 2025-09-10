package me.honchkrow.thirdperson.player;

import lombok.Getter;
import lombok.Setter;

public class InputDirection {

    @Getter
    @Setter
    private boolean forward = false;
    @Getter
    @Setter
    private boolean backward = false;
    @Getter
    @Setter
    private boolean left = false;
    @Getter
    @Setter
    private boolean right = false;


    public InputDirection(boolean forward, boolean backward, boolean left, boolean right){
        this.forward = forward;
        this.backward = backward;
        this.left = left;
        this.right = right;
    }

}
