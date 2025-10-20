# RAG Evaluation System

## Overview

This evaluation system uses **LLM-as-a-judge** to assess the quality of your RAG pipeline across four key metrics:

### Evaluation Metrics

1. **Faithfulness/Groundedness** (1-5)
   - Does the answer stay true to the retrieved context?
   - Detects hallucinations and unsupported claims
   - Score 5: All claims fully supported by context
   - Score 1: Mostly fabricated information

2. **Answer Relevance** (1-5)
   - Does the answer address the user's query?
   - Checks if response is on-topic and useful
   - Score 5: Directly and comprehensively answers query
   - Score 1: Completely off-topic

3. **Context Relevance** (1-5)
   - Are the retrieved chunks relevant to the query?
   - Assesses retrieval quality before generation
   - Score 5: All chunks highly relevant
   - Score 1: Completely irrelevant context

4. **Answer Quality** (1-5)
   - Is the answer well-structured and complete?
   - Evaluates clarity, coherence, completeness
   - Score 5: Excellent quality, professional
   - Score 1: Incoherent or unusable

## Configuration

In `application.properties`:

```properties
# Use a more capable model for judging (typically GPT-4)
quizmate.evaluation.judge-model=gpt-4

# Minimum score (1-5) to consider a metric "passing"
quizmate.evaluation.pass-threshold=4
```

## Usage

### 1. Evaluate a Single Query

**Endpoint:** `POST /api/evaluation/evaluate-query`

**Request Body:**
```json
{
  "query": "What is database normalization?",
  "source": "SystemDesignInterview",
  "numberOfQuestions": 3,
  "topVectorResults": 5
}
```

**Response:**
```json
{
  "testCase": {
    "query": "What is database normalization?",
    "retrievedContext": ["chunk1...", "chunk2..."],
    "generatedAnswer": "...",
    "groundTruth": null,
    "source": "SystemDesignInterview"
  },
  "results": [
    {
      "metric": "FAITHFULNESS",
      "score": 5,
      "reasoning": "All claims are directly supported by the context",
      "passed": true
    },
    {
      "metric": "ANSWER_RELEVANCE",
      "score": 4,
      "reasoning": "Answers the query but could include more examples",
      "passed": true
    },
    {
      "metric": "CONTEXT_RELEVANCE",
      "score": 5,
      "reasoning": "Retrieved chunks are highly relevant to normalization",
      "passed": true
    },
    {
      "metric": "ANSWER_QUALITY",
      "score": 4,
      "reasoning": "Clear and structured, minor formatting improvements possible",
      "passed": true
    }
  ],
  "overallScore": 4.5,
  "overallPassed": true
}
```

### 2. Evaluate a Batch of Test Cases

**Endpoint:** `POST /api/evaluation/evaluate-batch`

**Request Body:**
```json
[
  {
    "query": "What is database normalization?",
    "retrievedContext": ["..."],
    "generatedAnswer": "...",
    "groundTruth": null,
    "source": "SystemDesignInterview"
  },
  {
    "query": "Explain ACID properties",
    "retrievedContext": ["..."],
    "generatedAnswer": "...",
    "groundTruth": null,
    "source": "SystemDesignInterview"
  }
]
```

**Response:** Array of evaluation reports

## Creating Test Datasets

### Option 1: Create test cases manually

```json
[
  {
    "query": "What is CAP theorem?",
    "retrievedContext": null,
    "generatedAnswer": null,
    "groundTruth": "CAP theorem states that...",
    "source": "SystemDesignInterview"
  }
]
```

### Option 2: Run queries and save results for evaluation

1. Call `/api/quiz` with your queries
2. Save the responses
3. Package them as test cases
4. Run evaluation

## Interpreting Results

### Overall Score
- **4.5-5.0**: Excellent - production ready
- **4.0-4.4**: Good - minor improvements needed
- **3.0-3.9**: Adequate - significant improvements recommended
- **< 3.0**: Poor - major issues, not production ready

### Common Issues and Fixes

| Low Score Metric | Possible Cause | Solution |
|-----------------|----------------|----------|
| Faithfulness | Hallucinations | Use stronger system prompts, lower temperature |
| Answer Relevance | Poor retrieval | Improve query understanding, adjust top-k |
| Context Relevance | Bad retrieval | Tune embedding model, improve chunking |
| Answer Quality | Poor generation | Use better LLM, improve prompts |

## Best Practices

1. **Use GPT-4 as judge** - More reliable than GPT-3.5
2. **Set pass-threshold to 4** - Ensures high quality
3. **Create diverse test cases** - Cover edge cases and common queries
4. **Run evaluations regularly** - After any pipeline changes
5. **Track trends over time** - Monitor if changes improve or degrade quality

## Example: Testing After Configuration Changes

```bash
# Before changing chunk size
curl -X POST http://localhost:8080/api/evaluation/evaluate-query \
  -H "Content-Type: application/json" \
  -d '{
    "query": "What is database sharding?",
    "source": "SystemDesignInterview",
    "numberOfQuestions": 3,
    "topVectorResults": 5
  }'

# Note the scores

# Change chunk size in application.properties
quizmate.chunking.max-tokens=1024

# Test again and compare scores
```

## Cost Considerations

Each evaluation calls the judge model 4 times (once per metric).
With GPT-4:
- Single query evaluation: ~4 API calls
- Batch of 10 queries: ~40 API calls

Consider using GPT-4-turbo or GPT-3.5-turbo for cost savings during development.

## Advanced: Custom Metrics

To add custom evaluation metrics:

1. Add to `EvaluationMetric` enum
2. Create prompt builder method in `EvaluationService`
3. Add evaluation method
4. Call it in `evaluate()` method

Example: Adding "Conciseness" metric
```java
private EvaluationResult evaluateConciseness(TestCase testCase) {
    String prompt = buildConcisenessPrompt(
        testCase.query(),
        testCase.generatedAnswer()
    );
    return executeJudgment(EvaluationMetric.CONCISENESS, prompt);
}
```
