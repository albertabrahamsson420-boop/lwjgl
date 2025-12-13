package com.example;
import static org.lwjgl.glfw.GLFW.*;

public class LevelEditorScene extends Scene{

    private boolean changingScene = false;
    private float timeToChangeScene = 2;
    public LevelEditorScene(){

    }
    @Override
    public void update(float dt){
        if( !changingScene &&KeyListener.isKeyPressed(GLFW_KEY_SPACE)){
            changingScene = true;
        }
        if(changingScene && timeToChangeScene > 0)
        {
            timeToChangeScene -= dt;
            App.r -= dt * 5.0f;
            App.g -= dt * 5.0f;
            App.b -= dt * 5.0f;
        } else if (changingScene){
            App.ChangeScene(1);
        }
    }
}
