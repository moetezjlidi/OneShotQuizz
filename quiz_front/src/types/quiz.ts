export enum CategoryType {
  GENERAL_KNOWLEDGE = "GENERAL_KNOWLEDGE",
  SCIENCE = "SCIENCE",
  HISTORY = "HISTORY",
  SPORTS = "SPORTS",
  ENTERTAINMENT = "ENTERTAINMENT",
  TECHNOLOGY = "TECHNOLOGY",
  ART = "ART",
  LITERATURE = "LITERATURE",
  GEOGRAPHY = "GEOGRAPHY",
  MATHEMATICS = "MATHEMATICS",
  POP_CULTURE = "POP_CULTURE",
  MUSIC = "MUSIC",
  MOVIES = "MOVIES",
  COMPUTER_SCIENCE = "COMPUTER_SCIENCE",
  BUSINESS = "BUSINESS",
  HEALTH = "HEALTH",
  EDUCATION = "EDUCATION",
  GAMING = "GAMING"
}

export enum QuizStatus {
  DRAFT = "DRAFT",
  PUBLISHED = "PUBLISHED",
  ARCHIVED = "ARCHIVED"
}

export interface CreateQuizRequest {
  title: string;
  description: string;
  timeLimitSeconds: number;
  category: CategoryType;
}

export interface QuizResponse {
  id: number;
  title: string;
  description: string;
  timeLimitSeconds: number;
  category: CategoryType;
  status: QuizStatus;
  creatorId: number;
  creatorUsername: string;
  questionCount: number;
  upvoteCount: number;
  hasUserAttempted?: boolean;
  nbParticipation: number;
}

export enum QuestionType {
  MULTIPLE_CHOICE = "MULTIPLE_CHOICE",
  TRUE_FALSE = "TRUE_FALSE"
}

export interface OptionRequest {
  text: string;
  isCorrect: boolean;
}

export interface CreateQuestionRequest {
  text: string;
  type: QuestionType;
  options: OptionRequest[];
}

export interface OptionResponse {
  id: number;
  text: string;
  isCorrect: boolean;
}

export interface QuestionResponse {
  id: number;
  text: string;
  type: QuestionType;
  options: OptionResponse[];
  nbGoodAnswers: number;
}

export interface PageResponse<T> {
  content: T[];
  totalPages: number;
  totalElements: number;
  size: number;
  number: number;
}

// Types for taking a quiz
export interface OptionTakeDTO {
  id: number;
  text: string;
}

export interface QuestionTakeDTO {
  id: number;
  text: string;
  type: QuestionType;
  options: OptionTakeDTO[];
}

export interface QuizTakeDTO {
  id: number;
  title: string;
  description: string;
  timeLimitSeconds: number;
  category: CategoryType;
  questions: QuestionTakeDTO[];
  totalQuestions: number;
}

// Types for submitting answers
export interface QuestionAnswerDTO {
  questionId: number;
  selectedOptionIds: number[];
}

export interface QuizSubmissionDTO {
  quizId: number;
  answers: QuestionAnswerDTO[];
}

// Types for quiz results
export interface QuestionResultDTO {
  questionId: number;
  questionText: string;
  isCorrect: boolean;
  options: OptionTakeDTO[];
  selectedOptionIds: number[];
  correctOptionIds: number[];
  scorePercentage: number;
}

export interface QuizResultDTO {
  quizId: number;
  quizTitle: string;
  totalQuestions: number;
  correctAnswers: number;
  incorrectAnswers: number;
  scorePercentage: number;
  questionResults: QuestionResultDTO[];
}

// Types for attempts history
export interface AttemptDTO {
  id: number;
  quizId: number;
  quizTitle: string;
  userId: number;
  username: string;
  startedAt: string;
  completedAt: string;
  score: number;
  totalQuestions: number;
  correctAnswers: number;
}

export interface AttemptDetailDTO {
  id: number;
  quizId: number;
  quizTitle: string;
  userId: number;
  username: string;
  startedAt: string;
  completedAt: string;
  score: number;
  totalQuestions: number;
  correctAnswers: number;
  incorrectAnswers: number;
  scorePercentage: number;
  questionResults: QuestionResultDTO[];
}
