import api from "./axiosConfig";
import {
    type CreateQuizRequest, type QuizResponse, type CreateQuestionRequest, type QuestionResponse,
    CategoryType, type PageResponse,
    type QuizResultDTO,
    type QuizSubmissionDTO,
    type QuizTakeDTO,
    type AttemptDTO,
    type AttemptDetailDTO
} from "@/types/quiz";

export const createQuiz = async (quizData: CreateQuizRequest): Promise<QuizResponse> => {
    const response = await api.post<QuizResponse>("/quizzes", quizData);
    return response.data;
};

export const getQuizById = async (id: number): Promise<QuizResponse> => {
    const response = await api.get<QuizResponse>(`/quizzes/${id}`);
    return response.data;
};

export const getMyQuizzes = async (page: number, size: number): Promise<PageResponse<QuizResponse>> => {
    const response = await api.get<PageResponse<QuizResponse>>("/quizzes/my-quizzes", { params: { page, size } });
    return response.data;
};

export const addQuestion = async (quizId: number, questionData: CreateQuestionRequest): Promise<QuestionResponse> => {
    const response = await api.post<QuestionResponse>(`/quizzes/${quizId}/questions`, questionData);
    return response.data;
};

export const getQuestions = async (quizId: number): Promise<QuestionResponse[]> => {
    const response = await api.get<QuestionResponse[]>(`/quizzes/${quizId}/questions`);
    return response.data;
};


export const updateQuestion = async (quizId: number, questionId: number, questionData: CreateQuestionRequest): Promise<QuestionResponse> => {
    const response = await api.put<QuestionResponse>(`/quizzes/${quizId}/questions/${questionId}`, questionData);
    return response.data;
};

export const deleteQuestion = async (quizId: number, questionId: number): Promise<void> => {
    await api.delete(`/quizzes/${quizId}/questions/${questionId}`);
};

export const getQuizzesByCategory = async (category: CategoryType | undefined, page: number, size: number): Promise<PageResponse<QuizResponse>> => {
    const response = await api.get<PageResponse<QuizResponse>>("/quizzes", { params: { category, page, size } });
    return response.data;
};

export const publishQuiz = async (quizId: number): Promise<QuizResponse> => {
    const response = await api.patch<QuizResponse>(`/quizzes/${quizId}/publish`);
    return response.data;
};

export const getQuizForTaking = async (quizId: number): Promise<QuizTakeDTO> => {
    const response = await api.get<QuizTakeDTO>(`/quizzes/${quizId}/take`);
    return response.data;
};

export const submitQuiz = async (submission: QuizSubmissionDTO): Promise<QuizResultDTO> => {
    const response = await api.post<QuizResultDTO>('/quizzes/submit', submission);
    return response.data;
};


export const getUserAttempts = async ( page: number, size: number): Promise<PageResponse<AttemptDTO>> => {
  const response = await api.get<PageResponse<AttemptDTO>>('/quizzes/attempts', { params: { page, size } });
  return response.data;
};

export const getAttemptDetail = async (attemptId: number): Promise<AttemptDetailDTO> => {
    const response = await api.get<AttemptDetailDTO>(`/quizzes/attempts/${attemptId}`);
    return response.data;
};

export const toggleQuizUpvote = async (quizId: number): Promise<boolean> => {
    const response = await api.post(`/quizzes/${quizId}/upvote`);
    return response.data;
};

export const hasUserUpvoted = async (quizId: number): Promise<boolean> => {
    const response = await api.get(`/quizzes/${quizId}/has-upvoted`);
    return response.data;
};
