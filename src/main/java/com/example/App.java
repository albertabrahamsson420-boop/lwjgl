package com.example;
import org.lwjgl.*;
import org.lwjgl.glfw.*;
import org.lwjgl.opengl.*;
import org.lwjgl.system.*;

import java.nio.*;
import java.util.*;
import java.io.*;
import static org.lwjgl.glfw.Callbacks.*;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.system.MemoryStack.*;
import static org.lwjgl.system.MemoryUtil.*;

public class App {

	// The window handle
	private long window;
	private String title;
	private float r = 1,g = 1,b = 1,a = 1;
	private boolean fadeToBlack = false;
	private float rChange = 0.03f,gChange = 0.02f,bChange = 0.01f;
	private int spaceCounter = 0;
	public void run(Scanner Fil) {
		System.out.println("Hello LWJGL " + Version.getVersion() + "!");

		init();
		loop(Fil);

		// Free the window callbacks and destroy the window
		glfwFreeCallbacks(window);
		glfwDestroyWindow(window);

		// Terminate GLFW and free the error callback
		glfwTerminate();
		glfwSetErrorCallback(null).free();
	}

	private void init() {
		// Setup an error callback. The default implementation
		// will print the error message in System.err.
		GLFWErrorCallback.createPrint(System.err).set();

		// Initialize GLFW. Most GLFW functions will not work before doing this.
		if ( !glfwInit() )
			throw new IllegalStateException("Unable to initialize GLFW");

		// Configure GLFW
		glfwDefaultWindowHints(); // optional, the current window hints are already the default
		glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE); // the window will stay hidden after creation
		glfwWindowHint(GLFW_RESIZABLE, GLFW_TRUE); // the window will be resizable
        glfwWindowHint(GLFW_MAXIMIZED, GLFW_TRUE);
		// Create the window
		title = "Hello world";
		window = glfwCreateWindow(300, 300, title, NULL, NULL);
		if ( window == NULL )
			throw new RuntimeException("Failed to create the GLFW window");

		// Setup a key callback. It will be called every time a key is pressed, repeated or released.
		glfwSetKeyCallback(window, (window, key, scancode, action, mods) -> {
			if ( key == GLFW_KEY_ESCAPE && action == GLFW_RELEASE )
				glfwSetWindowShouldClose(window, true); // We will detect this in the rendering loop
		});

		// Get the thread stack and push a new frame
		try ( MemoryStack stack = stackPush() ) {
			IntBuffer pWidth = stack.mallocInt(1); // int*
			IntBuffer pHeight = stack.mallocInt(1); // int*

			// Get the window size passed to glfwCreateWindow
			glfwGetWindowSize(window, pWidth, pHeight);

			// Get the resolution of the primary monitor
			GLFWVidMode vidmode = glfwGetVideoMode(glfwGetPrimaryMonitor());

			// Center the window
			glfwSetWindowPos(
				window,
				(vidmode.width() - pWidth.get(0)) / 2,
				(vidmode.height() - pHeight.get(0)) / 2
			);
		} // the stack frame is popped automatically
        glfwSetCursorPosCallback(window, MouseListener::mousePosCallback);
        glfwSetMouseButtonCallback(window, MouseListener::mouseButtonCallback);
        glfwSetScrollCallback(window, MouseListener::mouseScrollCallback);
        glfwSetKeyCallback(window,KeyListener::keyCallback);
		// Make the OpenGL context current
		glfwMakeContextCurrent(window);
		// Enable v-sync
		glfwSwapInterval(1);

		// Make the window visible
		glfwShowWindow(window);
	}

	private void loop(Scanner filen) {
		// This line is critical for LWJGL's interoperation with GLFW's
		// OpenGL context, or any context that is managed externally.
		// LWJGL detects the context that is current in the current thread,
		// creates the GLCapabilities instance and makes the OpenGL
		// bindings available for use.
		GL.createCapabilities();

		// Set the clear color
		
        
		// Run the rendering loop until the user has attempted to close
		// the window or has pressed the ESCAPE key.
		while ( !glfwWindowShouldClose(window) ) {
			glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT); // clear the framebuffer
			if(KeyListener.isKeyPressed(GLFW_KEY_ESCAPE)){
						glfwSetWindowShouldClose(window, true);
					}

			if(KeyListener.isKeyPressed(GLFW_KEY_SPACE)){
				fadeToBlack = true;
				// if(fadeToBlack){
				// 	fadeToBlack = false;
				// }else{
				// 	fadeToBlack = true;
				// }
				spaceCounter += 1;
			}
			else
			{
				fadeToBlack = false;
			}
			glClearColor(r, g, b, a);
			if(fadeToBlack){
				r -= 0.01f;
				g -= 0.01f;
				b -= 0.01f;
			}else {
				r -= rChange;
				g -= gChange;
				b -= bChange;
				if(r <= 0 || r > 1){
					rChange = -rChange;
				}
				if(g <= 0 || g > 1){
					gChange = -gChange;
				}
				if(b <= 0 || b > 1){
					bChange = -bChange;
				}          
			}
			if(r <= 0&& g <= 0 && b<= 0)
			{
				glfwSetWindowShouldClose(window, true);
			}
			glfwSwapBuffers(window); // swap the color buffers

			// Poll for window events. The key callback above will only be
			// invoked during this call.
			glfwPollEvents();
		}
		
		if(filen.hasNextInt()){
			int highscore = filen.nextInt();
			if(spaceCounter < highscore){
				try {
					highscore = spaceCounter;
					FileWriter myWriter = new FileWriter("High_score.txt");
					myWriter.write( highscore + " Current highscore ");
					myWriter.close();  // must close manually
					System.out.println("Successfully wrote to the file.");
    		} catch (IOException e) {
      			System.out.println("An error occurred.");
				}                                                                
				       
		}System.out.println("Your score: " + spaceCounter + "\nHighscore: " + highscore);
		}else{ 
			int highscore = 0      ;
			try {	
					highscore = spaceCounter;
					FileWriter myWriter = new FileWriter("High_sc       ore.txt");     
					myWriter.write(  spaceCounter + " Current highscore " );
					myWriter.close();  // must close manually
					System.out.println(" Successfully wrote to the file.");              
    		} catch (IOException e) {
      			System.out.println("An error occurred.");
				}
				System.out.println("Your score: " + spaceCounter + "\nHighscore: " + highscore);
		}
		
	}

	public static void main(String[] args) throws IOException {
		
		File minFil = new File("High_score.txt");
		minFil.createNewFile();
		Scanner fil = new Scanner(minFil);
		new App().run(fil);
	}

}