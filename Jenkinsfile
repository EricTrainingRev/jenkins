// Jenkinsfile — declarative pipeline for the jenkins Maven project.
// Stages run top-to-bottom and a failing stage aborts the pipeline,
// so later stages only run if everything before them succeeded.

pipeline {
    // "any" = run on whichever node Jenkins has available. Today that is
    // only the built-in node; when a worker node is added later, Jenkins
    // will start using it automatically without changing this file.
    agent any

    stages {
        // 1. Checkout — clone the repository.
        // "checkout scm" pulls the repo/branch configured in the Jenkins job
        // (https://github.com/EricTrainingRev/jenkins.git, main). The URL
        // lives in the job config, not here, so this file works for any repo.
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        // 2. Build — compile the source code.
        // "mvn compile" compiles src/main/java into target/classes. If any
        // source file fails to compile, Maven exits non-zero, the sh step
        // fails, and the pipeline stops here — Test and Package never run.
        stage('Build') {
            steps{
                sh 'mvn compile'
            }
        }

        // 3. Test — run the unit tests.
        // "mvn test" runs the JUnit 5 tests in src/test/java. A failing test
        // fails this stage and aborts the pipeline, so Package is skipped.
        // The post block publishes the surefire XML reports to the Jenkins
        // UI (test trend graph, pass/fail history) — "always" means it runs
        // whether the tests passed or failed.
        stage('Test') {
            steps {
                sh 'mvn test'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
                }
            }
        }

        // 4. Package — build the distributable artifact.
        // Only reached if Build and Test both succeeded. "mvn package" runs
        // the maven-shade-plugin, producing the fat jar
        // target/jenkins-1.0-SNAPSHOT.jar with com.revature.App as the main
        // class. -DskipTests avoids re-running the tests from stage 3
        // (package would otherwise re-run them, since the test phase comes
        // before package in Maven's lifecycle).
        stage('Package') {
            steps {
                sh 'mvn package -DskipTests'
            }
        }
    }

    // Runs after all stages finish. "success" = only when the whole pipeline
    // is green. Saves the built jar as a build artifact so it can be
    // downloaded from the build page — without this, the jar is deleted
    // when the workspace is cleaned up.
    post {
        success {
            archiveArtifacts artifacts: 'target/jenkins*.jar', fingerprint: true
        }
    }
}
