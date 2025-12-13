package com.example;

import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*; // VAOs
import java.nio.FloatBuffer;
import java.nio.IntBuffer;

import org.lwjgl.BufferUtils;

import static org.lwjgl.opengl.GL15.*; // VBOs

public class LevelEditorScene extends Scene{
    private String vertexShaderSource = 
                "#version 330 core \r\n" + //
                "layout (location=0) in vec3 aPos;\r\n" + //
                "layout (location=1) in vec4 aColor;\r\n" + //
                "\r\n" + //
                "out vec4 fColor;\r\n" + //
                "\r\n" + //
                "void main()\r\n" + //
                "{\r\n" + //
                "    fColor = aColor;\r\n" + //
                "    gl_Position = vec4(aPos, 1.0);\r\n" + //
                "}";
    private String fragmentShaderSource = 
                "#version 330 core\r\n" + //
                "in vec4 fColor;\r\n" + //
                "\r\n" + //
                "out vec4 color;\r\n" + //
                "\r\n" + //
                "void main()\r\n" + //
                "{\r\n" + //
                "    color = fColor;\r\n" + //
                "}\r\n" + //
                "";
    private int vertexID, fragmentID, shaderProgram;
    private float[] vertexArray = {
        //position                         //color
         0.5f,-0.5f, 0.0f,                 1.0f, 0.0f, 0.0f, 1.0f,
        -0.5f, 0.5f, 0.0f,                  0.0f, 1.0f, 0.0f, 1.0f,
         0.5f, 0.5f, 0.0f,                  0.0f, 0.0f, 1.0f, 1.0f,
        -0.5f,-0.5f, 0.0f,                  1.0f, 1.0f, 0.0f, 1.0f
    };
    // IMPORTANT: Must be in counter-clockwise order
    private int[] elementArray = {
        /*
                    x 0          x 2




                    x 3          x 1
        
        */
        2, 1, 0, //top right triangle
        0, 1, 3 // bottom left triangle

    };
    private int vaoID,vboID, eboID;
    public LevelEditorScene(){

    }
    @Override
    public void init(){
        //first load and compile vertex shader
        vertexID = glCreateShader(GL_VERTEX_SHADER);
        glShaderSource(vertexID,vertexShaderSource);
        glCompileShader(vertexID);
        
        int success = glGetShaderi(vertexID, GL_COMPILE_STATUS );
        if(success == GL_FALSE){
            int len = glGetShaderi(vertexID, GL_INFO_LOG_LENGTH);
            System.out.println("ERROR: 'defaultShader.glsl'   vertex shader compilation failed");
            System.out.println("" + glGetShaderInfoLog(vertexID, len));
            assert false : "";
        }
          fragmentID = glCreateShader(GL_FRAGMENT_SHADER);
        glShaderSource(fragmentID,fragmentShaderSource);
        glCompileShader(fragmentID);
        
        success = glGetShaderi(fragmentID, GL_COMPILE_STATUS );
        if(success == GL_FALSE){
            int len = glGetShaderi(fragmentID, GL_INFO_LOG_LENGTH);
            System.out.println("ERROR: 'defaultShader.glsl'   fragment shader compilation failed");
            System.out.println("" + glGetShaderInfoLog(fragmentID, len));
            assert false : "";
        }
        // link shaders and check for errors
        shaderProgram = glCreateProgram();
        glAttachShader(shaderProgram,vertexID);
        glAttachShader(shaderProgram,fragmentID);
        glLinkProgram(shaderProgram);

        //check for linking errors
        success = glGetProgrami(shaderProgram,GL_LINK_STATUS);
        if(success == GL_FALSE){
            int len = glGetProgrami(shaderProgram,GL_INFO_LOG_LENGTH );
            System.out.println("ERROR: 'defaultShader.glsl'   linking of shaders failed");
            System.out.println("" + glGetProgramInfoLog(shaderProgram, len));
            assert false : "";
        }
        //generate vao vbo ebo
        vaoID = glGenVertexArrays();
        glBindVertexArray(vaoID);
        // create a float buffer of vertices 
        FloatBuffer vertexBuffer = BufferUtils.createFloatBuffer(vertexArray.length);
        vertexBuffer.put(vertexArray).flip();

        //create vbo upload vertex buffer
        vboID = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, vboID);
        glBufferData(GL_ARRAY_BUFFER, vertexBuffer, GL_STATIC_DRAW);

        // create the indicies 
        IntBuffer elementBuffer = BufferUtils.createIntBuffer(elementArray.length);
        elementBuffer.put(elementArray).flip();

        eboID = glGenBuffers();
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, eboID);
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, elementBuffer, GL_STATIC_DRAW);

        // add the vertex attribute pointers 
        int positionsSize = 3;
        int colorSize = 4;
        int floatSizeBytes = 4;
        int vertexSizeBytes = (positionsSize + colorSize) * floatSizeBytes;
        glVertexAttribPointer(0,positionsSize, GL_FLOAT, false, vertexSizeBytes, 0);
        glEnableVertexAttribArray(0);

        glVertexAttribPointer(1, colorSize, GL_FLOAT, false, vertexSizeBytes, positionsSize * floatSizeBytes);
        glEnableVertexAttribArray(1);
    }
    @Override
    public void update(float dt){
       //bind shader program
       glUseProgram(shaderProgram);
       //bind the vao
       glBindVertexArray(vaoID);

       //enable vertex attributes pointers
       glEnableVertexAttribArray(0);
       glEnableVertexAttribArray(1);


       glDrawElements(GL_TRIANGLES,elementArray.length,  GL_UNSIGNED_INT, 0);

       //unbind everything
       glDisableVertexAttribArray(0);
       glDisableVertexAttribArray(1);
       glBindVertexArray(0);
      
       glUseProgram(0);
    }
}
