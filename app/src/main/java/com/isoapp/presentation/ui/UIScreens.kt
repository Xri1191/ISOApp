package com.isoapp.presentation.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.isoapp.domain.model.Project
import com.isoapp.presentation.viewmodel.ProjectViewModel
import com.isoapp.presentation.viewmodel.PartLibraryViewModel
import com.isoapp.presentation.viewmodel.DrawingViewModel
import com.isoapp.presentation.ui.drawing.DrawingCanvas
import com.isoapp.presentation.ui.drawing.DrawingToolbar
import com.isoapp.presentation.ui.drawing.ElementProperties
import com.isoapp.domain.model.Point2D
import com.isoapp.domain.model.DrawingElement
import androidx.compose.ui.viewinterop.AndroidView
import android.opengl.GLSurfaceView
import javax.microedition.khronos.opengles.GL10
import javax.microedition.khronos.egl.EGLConfig

// --- HomeScreen.kt ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: ProjectViewModel = hiltViewModel()
) {
    val projects by viewModel.projects.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ISO-App") },
                actions = {
                    IconButton(onClick = { navController.navigate("library") }) {
                        Icon(Icons.Default.Folder, "Bibliothek")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, "Neues Projekt")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(16.dp)
        ) {
            items(projects) { project ->
                ProjectCard(project) { navController.navigate("drawing/${project.drawingIds.firstOrNull()}") }
            }
        }
    }

    if (showDialog) {
        CreateProjectDialog(
            onDismiss = { showDialog = false },
            onCreate = { name ->
                viewModel.createProject(name)
                showDialog = false
            }
        )
    }
}

@Composable
fun ProjectCard(project: Project, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(project.name, style = MaterialTheme.typography.headlineSmall)
            Text(project.description ?: "", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun CreateProjectDialog(
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Neues Projekt erstellen") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Projektname") },
                singleLine = true
            )
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name) },
                enabled = name.isNotBlank()
            ) {
                Text("Erstellen")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Abbrechen")
            }
        }
    )
}

// --- PartLibraryScreen.kt ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartLibraryScreen(navController: NavController, viewModel: PartLibraryViewModel = hiltViewModel()) {
    val parts by viewModel.parts.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bauteilbibliothek") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Zurück")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding)) {
            items(parts) { part ->
                Card(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(part.name, style = MaterialTheme.typography.titleMedium)
                        Text(part.description, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

// --- DrawingScreen.kt ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrawingScreen(
    navController: NavController,
    drawingId: String,
    viewModel: DrawingViewModel = hiltViewModel()
) {
    LaunchedEffect(drawingId) {
        viewModel.loadDrawing(drawingId)
    }

    val drawing by viewModel.drawing.collectAsState()
    val selectedElement by viewModel.selectedElement.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(drawing.name) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Zurück")
                    }
                },
                actions = {
                    Button(onClick = { viewModel.saveDrawing() }) {
                        Text("Speichern")
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = { navController.navigate("viewer/$drawingId") }) {
                        Text("3D")
                    }
                }
            )
        }
    ) { padding ->
        Row(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // Zeichenfläche
            DrawingCanvas(
                drawing = drawing,
                onElementSelected = { point -> viewModel.selectElement(point) },
                onElementMoved = { offset -> viewModel.moveSelectedElement(offset) },
                modifier = Modifier.weight(1f)
            )

            // Toolbar und Eigenschaften
            Column(
                modifier = Modifier
                    .weight(0.3f)
                    .fillMaxHeight()
                    .padding(8.dp)
            ) {
                // Toolbar (vereinfacht)
                DrawingToolbar(
                    onElementAdded = { partId -> viewModel.addElement(partId, Point2D(200.0, 200.0)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                // Eigenschaften
                selectedElement?.let { element ->
                    ElementProperties(
                        element = element,
                        onUpdate = { updatedElement -> viewModel.updateSelectedElement(updatedElement) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

// --- Viewer3DScreen.kt ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Viewer3DScreen(navController: NavController, drawingId: String) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("3D-Viewer") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Zurück")
                    }
                }
            )
        }
    ) { padding ->
        AndroidView(
            modifier = Modifier.padding(padding).fillMaxSize(),
            factory = { context ->
                GLSurfaceView(context).apply {
                    setEGLContextClientVersion(2)
                    setRenderer(SimpleRenderer())
                    renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
                }
            }
        )
    }
}

// --- SimpleRenderer.kt (OpenGL ES 2.0 Boilerplate) ---

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer

class SimpleRenderer : GLSurfaceView.Renderer {

    private val vertexShaderCode =
        "uniform mat4 uMVPMatrix;" +
        "attribute vec4 vPosition;" +
        "void main() {" +
        "  gl_Position = uMVPMatrix * vPosition;" +
        "}"

    private val fragmentShaderCode =
        "precision mediump float;" +
        "uniform vec4 vColor;" +
        "void main() {" +
        "  gl_FragColor = vColor;" +
        "}"

    private val cubeCoords = floatArrayOf(
        -0.5f,  0.5f, 0.5f,
        -0.5f, -0.5f, 0.5f,
         0.5f, -0.5f, 0.5f,
         0.5f,  0.5f, 0.5f
    )

    private val color = floatArrayOf(0.2f, 0.709803922f, 0.898039216f, 1.0f)

    private var program: Int = 0
    private lateinit var vertexBuffer: FloatBuffer

    private fun loadShader(type: Int, shaderCode: String): Int {
        return GLES20.glCreateShader(type).also { shader ->
            GLES20.glShaderSource(shader, shaderCode)
            GLES20.glCompileShader(shader)
        }
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.8f, 0.8f, 0.8f, 1.0f)

        // Initialisiere Vertex Buffer
        val bb = ByteBuffer.allocateDirect(cubeCoords.size * 4)
        bb.order(ByteOrder.nativeOrder())
        vertexBuffer = bb.asFloatBuffer()
        vertexBuffer.put(cubeCoords)
        vertexBuffer.position(0)

        // Erstelle Shader Programm
        val vertexShader = loadShader(GLES20.GL_VERTEX_SHADER, vertexShaderCode)
        val fragmentShader = loadShader(GLES20.GL_FRAGMENT_SHADER, fragmentShaderCode)

        program = GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, vertexShader)
            GLES20.glAttachShader(it, fragmentShader)
            GLES20.glLinkProgram(it)
        }
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        GLES20.glUseProgram(program)

        // Zeichne einen einfachen Würfel (als Platzhalter für das Rohrleitungsnetz)
        val positionHandle = GLES20.glGetAttribLocation(program, "vPosition").also {
            GLES20.glEnableVertexAttribArray(it)
            GLES20.glVertexAttribPointer(
                it, 3, GLES20.GL_FLOAT, false, 12, vertexBuffer
            )
        }

        val colorHandle = GLES20.glGetUniformLocation(program, "vColor").also {
            GLES20.glUniform4fv(it, 1, color, 0)
        }

        // MVP Matrix (Implementiere einfache Rotationsmatrix)
        val mvpMatrixHandle = GLES20.glGetUniformLocation(program, "uMVPMatrix")
        val mvpMatrix = FloatArray(16)
        android.opengl.Matrix.setIdentityM(mvpMatrix, 0)
        // Einfache Rotation um die Z-Achse (simuliert Benutzerinteraktion)
        val angle = System.currentTimeMillis() % 10000L / 10000f * 360f
        android.opengl.Matrix.rotateM(mvpMatrix, 0, angle, 0f, 0f, 1f)
        GLES20.glUniformMatrix4fv(mvpMatrixHandle, 1, false, mvpMatrix, 0)

        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_FAN, 0, cubeCoords.size / 3)

        GLES20.glDisableVertexAttribArray(positionHandle)
    }
}
