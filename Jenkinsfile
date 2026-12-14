// Jenkinsfile — plugin-free declarative pipeline for the jenkins Maven project.
// Uses only core Jenkins steps (sh, dir, archiveArtifacts) plus plain shell
// git and maven. No Git plugin, no Pipeline: SCM Step plugin, no JUnit plugin.
// Stages run top-to-bottom and a failing stage aborts the pipeline, so later
// stages only run if everything before them succeeded.

pipeline {
    // "any" = run on whichever node Jenkins has available. Today that is
    // only the built-in node; when a worker node is added later, Jenkins
    // will start using it automatically without changing this file.
    agent any

    stages {
        // 1. Checkout — clone the repository with plain shell git.
        // The original used "checkout scm", but that step comes from the
        // Pipeline: SCM Step plugin. Without plugins we hardcode the URL
        // here (there is no job SCM config to pull it from). Cloning into
        // a "repo" subdirectory keeps this working even when the workspace
        // has leftovers from a previous build.
        stage('Checkout') {
            steps {
                sh '''
                    rm -rf repo
                    git clone https://github.com/EricTrainingRev/jenkins.git repo
                '''
            }
        }

        // 2. Build — compile the source code.
        // "dir('repo')" is a core step that runs the command inside the
        // cloned subdirectory. "mvn compile" compiles src/main/java into
        // target/classes. If any source file fails to compile, Maven exits
        // non-zero, the sh step fails, and the pipeline stops here — Test
        // and Package never run.
        stage('Build') {
            steps {
                dir('repo') {
                    sh 'mvn compile'
                }
            }
        }

        // 3. Test — run the unit tests.
        // "mvn test" runs the JUnit 5 tests in src/test/java. A failing test
        // fails this stage and aborts the pipeline, so Package is skipped.
        // NOTE: the original published results with the "junit" step, but
        // that step comes from the JUnit plugin, so it is left out here.
        // Test output still appears in the build console log; you just lose
        // the test trend graph in the Jenkins UI.
        stage('Test') {
            steps {
                dir('repo') {
                    sh 'mvn test'
                }
            }
        }

        // 4. Package — build the distributable artifact.
        // Only reached if Build and Test both succeeded. "mvn package" runs
        // the maven-shade-plugin, producing the fat jar
        // repo/target/jenkins-1.0-SNAPSHOT.jar with com.revature.App as the
        // main class. -DskipTests avoids re-running the tests from stage 3
        // (package would otherwise re-run them, since the test phase comes
        // before package in Maven's lifecycle).
        stage('Package') {
            steps {
                dir('repo') {
                    sh 'mvn package -DskipTests'
                }
            }
        }
    }

    // Runs after all stages finish. "success" = only when the whole pipeline
    // is green. archiveArtifacts is CORE Jenkins (not a plugin), so it stays.
    // Saves the built jar as a build artifact so it can be downloaded from
    // the build page — without this, the jar is deleted when the workspace
    // is cleaned up. The glob points into the repo/ subdirectory.
    post {
        success {
            archiveArtifacts artifacts: 'repo/target/jenkins*.jar', fingerprint: true
        }
    }
}
